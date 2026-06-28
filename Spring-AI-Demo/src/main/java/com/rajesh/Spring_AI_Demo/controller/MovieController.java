package com.rajesh.Spring_AI_Demo.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class MovieController {
    private ChatClient chatClient;

//    public MovieController(OpenAiChatModel model){
//        this.chatClient=ChatClient.create(model);
//    }
    public MovieController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("api/movies")
    public List<String> getMovies(@RequestParam String name){

        String message = """
            List Top 5 Movies of {name}
            {format}
            """;

        ListOutputConverter opCon = new ListOutputConverter(new DefaultConversionService());

        PromptTemplate template = new PromptTemplate(message);
        Prompt prompt = template.create(Map.of(
                "name", name,
                "format", opCon.getFormat()
        ));

        List<String> movies = opCon.convert(
                chatClient.prompt(prompt)
                        .call()
                        .content()
        );

        return movies;
    }
}
