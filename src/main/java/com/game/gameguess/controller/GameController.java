package com.game.gameguess.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Random;

@Controller
public class GameController {

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/start")
    public String startGame(HttpSession session) {
        Random random = new Random();
        int randomNumber = random.nextInt(10) + 1; // 1 to 100

        session.setAttribute("randomNumber", randomNumber);
        session.setAttribute("attemptsLeft", 3);

        return "redirect:/game";
    }

    @GetMapping("/game")
    public String gamePage(HttpSession session, Model model) {

        Integer attemptsLeft = (Integer) session.getAttribute("attemptsLeft");

        if (attemptsLeft == null) {
            return "redirect:/";
        }

        model.addAttribute("attemptsLeft", attemptsLeft);
        return "game";
    }

    @PostMapping("/guess")
    public String checkGuess(@RequestParam("guess") int guess,
                             HttpSession session,
                             Model model) {

        Integer randomNumber = (Integer) session.getAttribute("randomNumber");
        Integer attemptsLeft = (Integer) session.getAttribute("attemptsLeft");

        if (randomNumber == null || attemptsLeft == null) {
            return "redirect:/";
        }

        attemptsLeft--;

        session.setAttribute("attemptsLeft", attemptsLeft);

        if (guess == randomNumber) {
            model.addAttribute("message", "🎉 YOU WIN! Correct number: " + randomNumber);
            model.addAttribute("status", "win");
            return "result";
        }

        if (attemptsLeft == 0) {
            model.addAttribute("message", "😢 Better luck next time! Correct number was: " + randomNumber);
            model.addAttribute("status", "lose");
            return "result";
        }

        // If still attempts left
        String hint = (guess < randomNumber) ? "📉 Too low!" : "📈 Too high!";
        model.addAttribute("hint", hint);
        model.addAttribute("attemptsLeft", attemptsLeft);

        return "game";
    }

    @PostMapping("/restart")
    public String restart(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
