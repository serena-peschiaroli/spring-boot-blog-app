package com.serpes.springbootblogapp.controllers;

import com.serpes.springbootblogapp.models.Account;
import jakarta.validation.Valid;
import com.serpes.springbootblogapp.services.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class RegisterController {

    //auto-ijections
    @Autowired
    private AccountService accountService;

    //handles http get request
    @GetMapping("/register")
    public String getRegisterPage(Model model){
        Account account = new Account();
        model.addAttribute("account", account);
        return "register";
    }

    //TODO: implement validation on registration form
    //handle http post request using modelattribute
    //bind incoming data to Account object
    @PostMapping("/register")
    public String registerNewUser(@ModelAttribute("account") @Valid Account account,
                                  BindingResult bindingResult,
                                  Model model){
        if (bindingResult.hasErrors()) {
            return "register";
        }

        //persistence in database
        try {
            accountService.register(account);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("registrationError", ex.getMessage());
            return "register";
        }

        /* TODO: feedback to user
        *   add parameter to display messages after redirect
        * */

        //redirect user to login and prevents duplicate submissions
        return "redirect:/login?registered";


    }
}
