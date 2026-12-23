package com.scoopsmart.controller;

import com.scoopsmart.model.Flavour;
import com.scoopsmart.service.FlavourService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/flavours")
public class FlavourController {
    private final FlavourService flavours;

    public FlavourController(FlavourService flavours) { this.flavours = flavours; }

    @GetMapping
    public List<Flavour> all() { return flavours.findAll(); }
}
