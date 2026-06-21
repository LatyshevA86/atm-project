package ru.otus.atmservice.controller;

import java.util.HashMap;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.otus.atm.Denomination;
import ru.otus.atm.exception.ATMException;
import ru.otus.atmservice.service.AtmBusinessService;
import ru.otus.common.dto.WithdrawResult;
import ru.otus.security.AuthenticatedUser;

@Controller
public class AtmPageController {

    private final AtmBusinessService atmBusinessService;

    public AtmPageController(AtmBusinessService atmBusinessService) {
        this.atmBusinessService = atmBusinessService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/")
    public String dashboard(@AuthenticationPrincipal AuthenticatedUser user, Model model) {
        model.addAttribute("username", user.username());
        model.addAttribute("account", atmBusinessService.getAccount());
        model.addAttribute("atmBalance", atmBusinessService.getAtmBalance());
        model.addAttribute("cashCells", atmBusinessService.getCashCells());
        return "dashboard";
    }

    @GetMapping("/withdraw")
    public String withdrawPage(Model model) {
        model.addAttribute("account", atmBusinessService.getAccount());
        return "withdraw";
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestParam long amount, Model model, RedirectAttributes redirectAttributes) {
        try {
            WithdrawResult result = atmBusinessService.withdraw(amount);
            model.addAttribute("result", result);
            return "withdraw-result";
        } catch (ATMException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/withdraw";
        }
    }

    @GetMapping("/deposit")
    public String depositPage(Model model) {
        model.addAttribute("denominations", Denomination.values());
        model.addAttribute("account", atmBusinessService.getAccount());
        return "deposit";
    }

    @PostMapping("/deposit")
    public String deposit(@RequestParam Map<String, String> params, RedirectAttributes redirectAttributes) {
        try {
            Map<Denomination, Integer> banknotes = new HashMap<>();
            for (Denomination denomination : Denomination.values()) {
                String key = "denom_" + denomination.getValue();
                if (params.containsKey(key)) {
                    int count = Integer.parseInt(params.get(key));
                    if (count > 0) {
                        banknotes.put(denomination, count);
                    }
                }
            }
            atmBusinessService.deposit(banknotes);
            redirectAttributes.addFlashAttribute("message", "Внесение успешно");
            return "redirect:/";
        } catch (ATMException | NumberFormatException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/deposit";
        }
    }
}
