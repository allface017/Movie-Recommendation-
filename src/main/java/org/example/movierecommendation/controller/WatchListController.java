package org.example.movierecommendation.controller;

import lombok.RequiredArgsConstructor;
import org.example.movierecommendation.entity.WatchList;
import org.example.movierecommendation.service.WatchListService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class WatchListController {

    private final WatchListService watchListService;

    @GetMapping("/watchlist")
    public String watchList(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        List<WatchList> watchList = watchListService.getUserWatchList(principal.getName());
        model.addAttribute("watchList", watchList);
        model.addAttribute("username", principal.getName());

        return "watchlist";
    }
}
