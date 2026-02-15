package com.vkhoma.routingservice.route.controller;

import com.vkhoma.routingservice.route.dto.RouteResponse;
import com.vkhoma.routingservice.route.service.RouteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/routing")
public class RouteController {

    private final RouteService routeService;

    public RouteController(RouteService routeService) {
        this.routeService = routeService;
    }

    @GetMapping("/{fromCountry}/{toCountry}")
    public Mono<ResponseEntity<RouteResponse>> getRoute(
            @PathVariable String fromCountry,
            @PathVariable String toCountry
    ) {
        return routeService.findLandRoute(fromCountry, toCountry)
                .map(route -> ResponseEntity.ok(new RouteResponse(route)));
    }

}
