package ai_assistant.project;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.StringNode;

import java.lang.ref.PhantomReference;
import java.util.Map;
import java.util.Objects;

@org.springframework.stereotype.Service
public class Service {

    @Value("${gemini.api.url}")
    private String geminiApiUrl;

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    private final WebClient webClient = WebClient.create();
    private final ObjectMapper objectMapper;

    public Service( ObjectMapper objectMapper) {
        //this.webClient = WebClient.builder().build();
        this.objectMapper = objectMapper;
    }

    public String processContent(Request request){
        // build the prompt
        String prompt = buildPrompt(request);
        // querry the AI model api

        Map<String , Object> requestBody = Map.of(
                "contents" , new Object[] {
                        Map.of("parts" , new Object[] {
                                Map.of("text" , prompt)
                        })
                }
        );

        String response = webClient.post()
                .uri(geminiApiUrl + geminiApiKey)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();
        // parse the response

        // return the response

        return extractTextFromResponse(response);
    }

    private String extractTextFromResponse(String response) {
        try {
            GeminiResponse geminiResponse = objectMapper.readValue(response , GeminiResponse.class);
            if (geminiResponse.getCandidates() != null && !geminiResponse.getCandidates().isEmpty()) {
                GeminiResponse.Candidate firstCandidate = geminiResponse.getCandidates().get(0);
                if (firstCandidate.getContent() != null && firstCandidate.getContent().getParts() != null &&
                     !firstCandidate.getContent().getParts().isEmpty()) {
                    return firstCandidate.getContent().getParts().get(0).getText();
                }
            }
        }catch (Exception e) {
            return "Error Parsing: " + e.getMessage();
        }
        return "no content found!!";
    }

    private String buildPrompt(Request request) {
        StringBuilder prompt = new StringBuilder(" ");
        switch (request.getOperation()){
            case "summarize":
                prompt.append("Provide a concise summary of the following in simple and clear words \n\n");
                break;
            case "suggest":
                prompt.append("suggest what should i do of the following \n\n");
                break;
            default:
                throw new IllegalArgumentException(("unknown operation: " + request.getOperation()));
        }
        prompt.append(request.getContent());
        return prompt.toString();
    }
}
