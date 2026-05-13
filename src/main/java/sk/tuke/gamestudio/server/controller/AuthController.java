package sk.tuke.gamestudio.server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.WebApplicationContext;
import sk.tuke.gamestudio.service.GameUser;
import sk.tuke.gamestudio.service.UserService;
import sk.tuke.gamestudio.service.UserServiceException;

@Controller
@Scope(WebApplicationContext.SCOPE_SESSION)
public class AuthController {

    @Autowired
    private UserService userService;

    // Shared session state — injected into MazeController via Spring session scope
    private GameUser loggedUser = null;

    public GameUser getLoggedUser() { return loggedUser; }
    public boolean  isLoggedIn()    { return loggedUser != null; }

    // ------------------------------------------------------------------ //
    //  GET /login  — show login/register page                             //
    // ------------------------------------------------------------------ //
    @RequestMapping("/login")
    public String loginPage(
            @RequestParam(value = "error",    required = false) String error,
            @RequestParam(value = "success",  required = false) String success,
            @RequestParam(value = "redirect", required = false, defaultValue = "/maze") String redirect,
            Model model) {

        if (isLoggedIn()) return "redirect:" + redirect;

        model.addAttribute("error",    error);
        model.addAttribute("success",  success);
        model.addAttribute("redirect", redirect);
        return "login";
    }

    // ------------------------------------------------------------------ //
    //  POST /login                                                         //
    // ------------------------------------------------------------------ //
    @RequestMapping("/login/submit")
    public String doLogin(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam(value = "redirect", defaultValue = "/maze") String redirect,
            Model model) {
        try {
            loggedUser = userService.login(username, password);
            return "redirect:" + redirect;
        } catch (UserServiceException e) {
            return "redirect:/login?error=" + encode(e.getMessage());
        }
    }

    // ------------------------------------------------------------------ //
    //  POST /register                                                      //
    // ------------------------------------------------------------------ //
    @RequestMapping("/register/submit")
    public String doRegister(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam("password2") String password2,
            Model model) {

        if (!password.equals(password2))
            return "redirect:/login?error=" + encode("Passwords do not match.");

        try {
            userService.register(username, password);
            // Auto-login after register
            loggedUser = userService.login(username, password);
            return "redirect:/maze";
        } catch (UserServiceException e) {
            return "redirect:/login?error=" + encode(e.getMessage());
        }
    }

    // ------------------------------------------------------------------ //
    //  GET /logout                                                         //
    // ------------------------------------------------------------------ //
    @RequestMapping("/logout")
    public String logout() {
        loggedUser = null;
        return "redirect:/login?success=" + encode("You have been logged out.");
    }

    private String encode(String s) {
        return s.replace(" ", "+").replace("'", "%27");
    }
}