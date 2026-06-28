package com.rajesh.Spring_AI_Demo.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("api")
public class OpenAiController {

    private ChatClient chatClient;
    ChatMemory chatMemory= MessageWindowChatMemory.builder().build();

    @Autowired
    private VectorStore vectorStore;

    @Autowired
    private EmbeddingModel embeddingModel;

    // this is useful for multiple models to work with.
//    public OpenAiController(OpenAiChatModel chatModel){
//        this.chatClient= ChatClient.create(chatModel);
//    }

    //this is for One model usage
    public OpenAiController(ChatClient.Builder builder){
        this.chatClient=builder
                // for in memory we have to use this method defaultAdvisors().
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }
//rest api -> get
    @GetMapping("chat/{conversationId}/{message}") // open ai wants the conversationID just make it default
    public String getResponse(@PathVariable String message, @PathVariable String conversationId){
        // working with chatClient
//        String response=chatClient
//                .prompt(message)
//                .call()
//                .content();


        //In Memory chat model
        ChatResponse chatResponse=chatClient
                .prompt(message)
                .advisors(a -> a.param(
                        ChatMemory.CONVERSATION_ID,
                        conversationId))
                .call()
                .chatResponse();

        System.out.println(chatResponse.getMetadata().getModel());

        String response=chatResponse
                .getResult()
                .getOutput()
                .getText();

        return response;
    }

    @PostMapping("{conversationId}/recommend")
    public String recommend(@PathVariable String conversationId, @RequestParam String type, @RequestParam String year, @RequestParam String lang){
        //**** Prompt Engineering means you have to train the model what you want Response it in the Prompt ****
        String temp= """
                    I want to watch a {type} movie tonight with good rating,
                    looking for movies around this year {year},
                    The language i'm looking for is {lang},
                    Suggest one specific movie and tell the cast and length of the movie.
                """;

        PromptTemplate promptTemplate=new PromptTemplate(temp);
        Prompt prompt=promptTemplate.create(Map.of("type", type,"year",year,"lang",lang));

        String response = chatClient
                .prompt(prompt)
                .advisors(a -> a.param(
                        ChatMemory.CONVERSATION_ID,
                        conversationId))
                .call()
                .content();
        return response;
    }

    @PostMapping("embedding")
    public float[] embeddings(@RequestParam String text){
       return embeddingModel.embed(text);
    }

    @PostMapping("similarity")
    public double getSimilarity(@RequestParam String text1,@RequestParam String text2){
        float[] embedding1=embeddingModel.embed(text1);
        float[] embedding2=embeddingModel.embed(text2);

        double dotProduct = 0;
        double norm1 = 0;
        double norm2=0;

        for (int i = 0; i < embedding1.length; i++) {
            dotProduct+= embedding1[i]*embedding2[i];
            norm1 += Math.pow(embedding1[i],2);
            norm2 += Math.pow(embedding2[i],2);
        }
        return dotProduct*100 / (Math.sqrt(norm1)*Math.sqrt(norm2));
    }

    //similarity search in the Document
    @PostMapping("product")
    public List<Document> getProducts(@RequestParam String text){
//        return vectorStore.similaritySearch(text);
        return vectorStore.similaritySearch(SearchRequest.builder().query(text).topK(2).build());
    }

    @PostMapping("{conversationId}/ask")
    public String getAnswerUsingRag(@PathVariable String conversationId, @RequestParam String query){

        return chatClient
                .prompt(query)
                .advisors(a -> a.param(
                    ChatMemory.CONVERSATION_ID,
                    conversationId))
                .advisors(QuestionAnswerAdvisor.builder(vectorStore).build())
                .call()
                .content();
    }

}
