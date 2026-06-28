package com.rajesh.Spring_AI_Demo.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiImageModel;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;

@RestController
public class ImageController {

    private ChatClient chatClient;
    //OPen-AI image Model interface
    private OpenAiImageModel openAiImageModel;

    //for image prompt we are using the chat model
    public ImageController(OpenAiImageModel openAiImageModel, OpenAiChatModel chatModel){
        this.openAiImageModel=openAiImageModel;
        this.chatClient=ChatClient.create(chatModel);
    }

    // this is just get me the image in the B64Json String length
    // B64Json means this is a particular Image data by encoding for some security and if you want to show that particular image need decode
    //Using Bases64.getDecoder().decode(json_String).

    //Basically after generating image B64Json in String the Base64 is decode the json_String and generate the image in png format.
    @GetMapping(value = "image/{query}", produces = "image/png")
    public byte[] generateImage1(@PathVariable String query){
            //While the sending the Prompt you also specify the Options to set the Image properties
            // like height, width, quality and style etc.....
            ImagePrompt prompt=new ImagePrompt(query, OpenAiImageOptions.builder()
                    .height(1024)
                    .width(1024)
                    .quality("HD")
                    .build());
            //the openAiImageModel.call() is returns  the ImageResponse Object
            ImageResponse response = openAiImageModel.call(prompt);
            //returns the Json data B64Json in string format
            String json = response.getResult().getOutput().getB64Json();
            //return on the console string length
            System.out.println(json.length());
            //this will return the bytes of the images and real Object in PNG
            //It will store the json and decode the Json using Base64.getDecoder().
            return Base64.getDecoder().decode(json);
    }
    // Describe the image input as any kind of  image file
    @PostMapping("image/describe")
    public String describeImage(@RequestParam String query,@RequestParam MultipartFile file){

        return chatClient.prompt()
                .user(us ->us.text(query)
                        .media(MimeTypeUtils.IMAGE_JPEG,file.getResource()))
                .call()
                .content();
    }

}
