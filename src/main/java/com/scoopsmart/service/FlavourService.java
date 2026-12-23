package com.scoopsmart.service;

import com.scoopsmart.model.Flavour;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class FlavourService {
    private static final List<Flavour> MENU = List.of(
        new Flavour("Chocolate Gelato", 120, "classic", "stressed", false, "#5c3522", "2021-12-23 19 48 48 Chocolate gelato in Ashburn, Loudoun County, Virginia.jpg"),
        new Flavour("Vanilla", 90, "classic", "tired", false, "#f3dfa2", "Vanilla ice cream.jpg"),
        new Flavour("Chocolate and Mango", 130, "fruit", "happy", false, "#ffb01f", "Chocolate and mango icecream.jpg"),
        new Flavour("Strawberry Scoop", 100, "fruit", "happy", false, "#f26d85", "Strawberry scoop icecream.jpg"),
        new Flavour("Coffee", 130, "classic", "tired", false, "#8a5a36", "Coffee ice-cream at siri mane.jpg"),
        new Flavour("Coconut", 120, "special", "stressed", false, "#dfe9dc", "Coconut Ice Cream 2018-08-03 (2).jpg"),
        new Flavour("Pista Kulfi", 140, "special", "adventurous", false, "#9cbf6b", "Pista Kulfi.jpg"),
        new Flavour("Pistachio Biscotti", 160, "special", "adventurous", false, "#8fbf7a", "Pistachio ice cream with whipped mascarpone and pistachio biscotti.jpg"),
        new Flavour("Strawberry Sorbet", 130, "fruit", "happy", true, "#e8485f", "Strawberry sorbet (4525439412).jpg"),
        new Flavour("Mint Chocolate Chip", 140, "classic", "tired", false, "#9fe0c0", "Mint chocolate chip ice cream with sprinkles in a cup (13049646504).jpg"),
        new Flavour("Cookies and Cream", 150, "classic", "stressed", false, "#d9d3cc", "Cookies and cream.JPG"),
        new Flavour("Matcha", 170, "special", "adventurous", false, "#8cae5a", "Matcha ice cream 001.jpg"),
        new Flavour("Caramel Nut", 160, "classic", "happy", false, "#e9c9a8", "Caramel Nut Ice Cream 01.jpg"),
        new Flavour("Choco Chip", 130, "classic", "happy", false, "#e9c9a8", "Chocolate Chip Ice Cream 01.jpg"),
        new Flavour("Mocha Almond Fudge", 180, "special", "tired", false, "#e9c9a8", "Mocha almond fudge.JPG"),
        new Flavour("Mocha Chip", 160, "classic", "tired", false, "#e9c9a8", "Mocha Chip (16280548096).jpg"),
        new Flavour("Strawberries and Cream", 150, "fruit", "happy", false, "#e9c9a8", "Strawberry Ice Cream with Strawberries 01.jpg"),
        new Flavour("Dragon Fruit", 170, "fruit", "adventurous", false, "#e9c9a8", "Nieve de pitaya.png"),
        new Flavour("Sundae Supreme", 220, "sundae", "happy", false, "#e9c9a8", "Sprinkles, chocolate syrup and whipped cream on icecream.JPG"),
        new Flavour("Chocolate Soft Serve", 110, "sundae", "stressed", false, "#e9c9a8", "2017-09-05 20 16 13 Large serving of chocolate soft-serve ice cream at the Carvel off of Denow Road in Hopewell Township, Mercer County, New Jersey.jpg"),
        new Flavour("Choco Mint", 150, "special", "stressed", false, "#e9c9a8", "ChocolateMintIcecream.jpg"),
        new Flavour("Mango Cup", 140, "fruit", "happy", false, "#e9c9a8", "Mango kup.jpg"));

    public List<Flavour> findAll() { return MENU; }

    public Optional<Flavour> findByName(String name) {
        return MENU.stream().filter(f -> f.name().equals(name)).findFirst();
    }
}
