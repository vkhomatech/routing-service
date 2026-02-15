package com.vkhoma.routingservice.country.model;

import java.util.List;

public record Country(String cca3, List<String> borders) {
}
