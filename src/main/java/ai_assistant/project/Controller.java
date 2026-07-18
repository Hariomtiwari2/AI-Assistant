package ai_assistant.project;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/research")
@AllArgsConstructor
@CrossOrigin(origins = "*")
public class Controller {


    private final Service service;

    @PostMapping("/process")
    public ResponseEntity<String> processContent(@RequestBody Request request) {

        String result = service.processContent(request);
        return  ResponseEntity.ok(result);

    }



}
