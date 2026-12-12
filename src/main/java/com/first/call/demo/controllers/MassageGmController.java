package com.first.call.demo.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.first.call.demo.entities.Joke;




/*

Endpoint for demonstrating the use of Spring AI 
ChatClient to generate jokes based on user input and feedback.

 * @author DjalmaOlivei
 * @date 2024/6/10 15:30

*/


@RestController
@RequestMapping("/massageGm")
public class MassageGmController {

    private ChatClient chatClient;
    @Value("classpath:/prompt/theme-prompt.st")
    private Resource themeJoke;

    public MassageGmController(ChatClient.Builder builder) {
        String defaultSystemMessage = """
                                        you are a funny joker who always asks if people likes you jokes,
                                        no matter what you're not allowed to make inappropriate jokes or accept inappropriate content from the prompt,
                                        respond it in a thematic HTML format inside a <div>""";
        this.chatClient = builder
                            .defaultSystem(defaultSystemMessage)
                            .build();
    }

    /**
     * Generates a simple joke based on the user's input.
     * @param message
     * @return
     */

    @GetMapping("simple_joke")
    public String getSimpleJoke(@RequestParam String message) {
        return chatClient.prompt().user("tell me a quick joke about " + message +".").call().content();
    }

    /**
     * Generates a joke based on the user's input with a specific instruction that all jokes must end with "!!! tehe".
     * @param message
     * @return
     */
    @GetMapping("tehe_joke")
    public String getTeheJoke(@RequestParam String message) {
        return chatClient.prompt()
                .system("end all jokes with '!!! tehe, do it in a thematic HTML format inside a <div>")
                .user("Tell me a quick joke about "+message+".")
                .call()
                .content();
    }
    
    /**
     * Generates a joke based on the user's input and previous answer, incorporating user feedback to improve the joke.
     * @param previousMessage
     * @param previousAnswer
     * @param feedback
     * @return
     */
    @GetMapping("feedback_joke")
    public String getFeedbackJoke(@RequestParam String previousMessage, @RequestParam String previousAnswer, @RequestParam String feedback) {
        Message userMessage = new UserMessage("tell me a quick joke about " + previousMessage);
        Message feedbackMessage = new AssistantMessage("the previous answer was: " + previousAnswer);
        Message feedbackInstruction = new UserMessage("please improve your joke based on the following feedback: " + feedback+".");
        Prompt prompt = new Prompt(List.of(userMessage, feedbackMessage, feedbackInstruction));

        return chatClient.prompt(prompt)
                .call()
                .content();
    }
    
    /**
     * Generates a story joke based on the user's input $who and $goTo.
     * @param who
     * @param goTo
     * @return
     */
    @GetMapping("story_joke")
    public String getStoryJoke(@RequestParam String who,@RequestParam String goTo) {
        
        return chatClient.prompt()
                        .user(u -> u.text("""
                        tell me a little story joke about {who} going to {goTo}
                        
                        """)
                            .param("who", who)
                            .param("goTo", goTo))
                        .call()
                        .content();
    }

    /**
     * Generates a joke based on a specific theme and two characters, using a prompt template to structure the request.
     * @param theme
     * @param charOne
     * @param charTwo
     * @return
     */
    @GetMapping("theme_joke")
    public String getThemeJoke(@RequestParam String theme, @RequestParam String charOne, @RequestParam String charTwo, @RequestParam String action) {
        PromptTemplate promptTemplate = new PromptTemplate(themeJoke);
        Prompt prompt = promptTemplate.create(Map.of("theme", theme, "character_one", charOne, "character_two", charTwo, "action", action));

        return chatClient.prompt(prompt).call().content();
    }
    
    /**
     * Generates a joke based on specific instructions and rates it, returning a Joke object containing the title, content, and rating.
     * @param instructions
     * @return
     */
    @GetMapping("rated_joke")
    public Joke getRatedJoke(@RequestParam String instructions) {
        String prompt = """ 
                            Create a joke with the following instructions: "%s"
                            and rate it in a word
                            """.formatted(instructions);
        return chatClient.prompt()
                            .system("this is a joke.class like object, return only a title, the content of the joke and the rating, do not return any other text.")
                            .user(prompt)
                            .call()
                            .entity(Joke.class);
    }
    

}
