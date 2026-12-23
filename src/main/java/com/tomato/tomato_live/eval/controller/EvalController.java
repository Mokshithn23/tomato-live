
package com.tomato.tomato_live.eval.controller;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tomato.tomato_live.eval.dto.EvalActorsRequest;
import com.tomato.tomato_live.eval.dto.EvalActorsResponse;
import com.tomato.tomato_live.eval.service.EvalService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/eval")
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "app.eval",
        name = "enabled",
        havingValue = "true"
)
public class EvalController {

    private final EvalService evalService;

    @PostMapping("/actors")
    public ResponseEntity<EvalActorsResponse> createActors(

            @Valid @RequestBody EvalActorsRequest request

    ) {

        EvalActorsResponse response =
                evalService.createActors(request);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header("Pragma", "no-cache")
                .body(response);
    }
}
