package ru.otus.atmservice.controller;

import java.util.EnumMap;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.otus.atm.Denomination;
import ru.otus.atm.exception.ATMException;
import ru.otus.atmservice.constants.ViewNameConstants;
import ru.otus.atmservice.security.SecurityUtils;
import ru.otus.atmservice.service.AtmBusinessService;
import ru.otus.common.dto.WithdrawResult;
import ru.otus.security.AuthenticatedUser;

import static ru.otus.atmservice.constants.FormParamConstants.DENOM_PREFIX;
import static ru.otus.atmservice.constants.ModelAttributeConstants.ACCOUNT;
import static ru.otus.atmservice.constants.ModelAttributeConstants.ADMIN_OPERATION;
import static ru.otus.atmservice.constants.ModelAttributeConstants.ATM_BALANCE;
import static ru.otus.atmservice.constants.ModelAttributeConstants.CASH_CELLS;
import static ru.otus.atmservice.constants.ModelAttributeConstants.DENOMINATIONS;
import static ru.otus.atmservice.constants.ModelAttributeConstants.ERROR;
import static ru.otus.atmservice.constants.ModelAttributeConstants.MESSAGE;
import static ru.otus.atmservice.constants.ModelAttributeConstants.RESULT;
import static ru.otus.atmservice.constants.ModelAttributeConstants.SHOW_CASSETTES;
import static ru.otus.atmservice.constants.ModelAttributeConstants.USERNAME;
import static ru.otus.atmservice.constants.ViewNameConstants.DASHBOARD;
import static ru.otus.atmservice.constants.ViewNameConstants.WITHDRAW_RESULT;
import static ru.otus.atmservice.constants.WebPathConstants.DEPOSIT;
import static ru.otus.atmservice.constants.WebPathConstants.LOGIN;
import static ru.otus.atmservice.constants.WebPathConstants.REDIRECT_DEPOSIT;
import static ru.otus.atmservice.constants.WebPathConstants.REDIRECT_ROOT;
import static ru.otus.atmservice.constants.WebPathConstants.REDIRECT_WITHDRAW;
import static ru.otus.atmservice.constants.WebPathConstants.ROOT;
import static ru.otus.atmservice.constants.WebPathConstants.WITHDRAW;

@Controller
@RequiredArgsConstructor
public class AtmPageController {

    private final AtmBusinessService atmBusinessService;

    @GetMapping(LOGIN)
    public String loginPage() {
        return ViewNameConstants.LOGIN;
    }

    @GetMapping(ROOT)
    public String dashboard(@AuthenticationPrincipal AuthenticatedUser user, Model model) {
        model.addAttribute(USERNAME, user.username());
        boolean admin = SecurityUtils.isAdmin(user);
        model.addAttribute(SHOW_CASSETTES, admin);
        if (admin) {
            model.addAttribute(ATM_BALANCE, atmBusinessService.getAtmBalance());
            model.addAttribute(CASH_CELLS, atmBusinessService.getCashCells());
        } else {
            model.addAttribute(ACCOUNT, atmBusinessService.getAccount());
        }
        return DASHBOARD;
    }

    @GetMapping(WITHDRAW)
    public String withdrawPage(@AuthenticationPrincipal AuthenticatedUser user, Model model) {
        if (!SecurityUtils.isAdmin(user)) {
            model.addAttribute(ACCOUNT, atmBusinessService.getAccount());
        }
        return ViewNameConstants.WITHDRAW;
    }

    @PostMapping(WITHDRAW)
    public String withdraw(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam long amount,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            boolean admin = SecurityUtils.isAdmin(user);
            WithdrawResult result = atmBusinessService.withdraw(amount, admin);
            model.addAttribute(RESULT, result);
            model.addAttribute(ADMIN_OPERATION, admin);
            return WITHDRAW_RESULT;
        } catch (ATMException ex) {
            redirectAttributes.addFlashAttribute(ERROR, ex.getMessage());
            return REDIRECT_WITHDRAW;
        }
    }

    @GetMapping(DEPOSIT)
    public String depositPage(@AuthenticationPrincipal AuthenticatedUser user, Model model) {
        model.addAttribute(DENOMINATIONS, Denomination.values());
        if (!SecurityUtils.isAdmin(user)) {
            model.addAttribute(ACCOUNT, atmBusinessService.getAccount());
        }
        return ViewNameConstants.DEPOSIT;
    }

    @PostMapping(DEPOSIT)
    public String deposit(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam Map<String, String> params,
            RedirectAttributes redirectAttributes) {
        try {
            Map<Denomination, Integer> banknotes = new EnumMap<>(Denomination.class);
            for (Denomination denomination : Denomination.values()) {
                String key = DENOM_PREFIX + denomination.getValue();
                if (params.containsKey(key)) {
                    int count = Integer.parseInt(params.get(key));
                    if (count > 0) {
                        banknotes.put(denomination, count);
                    }
                }
            }
            atmBusinessService.deposit(banknotes, SecurityUtils.isAdmin(user));
            redirectAttributes.addFlashAttribute(MESSAGE, "Внесение успешно");
            return REDIRECT_ROOT;
        } catch (ATMException | NumberFormatException ex) {
            redirectAttributes.addFlashAttribute(ERROR, ex.getMessage());
            return REDIRECT_DEPOSIT;
        }
    }
}
