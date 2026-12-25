package org.hhu.chatgpt.web;

import org.hhu.chatgpt.application.applicationservice.BetreuerReadService;
import org.hhu.chatgpt.application.applicationservice.BetreuerWriteService;
import org.hhu.chatgpt.web.annotations.AdminOnly;
import org.hhu.chatgpt.web.form.BetreuerForm;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

@Controller
public class AdminController {

    private final BetreuerWriteService betreuerWriteService;
    private final BetreuerReadService betreuerReadService;

    public AdminController(BetreuerWriteService betreuerWriteService, BetreuerReadService betreuerReadService) {
        this.betreuerWriteService = betreuerWriteService;
        this.betreuerReadService = betreuerReadService;
    }

    @GetMapping("/admin")
    @AdminOnly
    public String admin(Model model) {
        model.addAttribute("betreuer", new BetreuerForm());
        model.addAttribute("betreuerListe", betreuerReadService.list());
        return "admin/admin";
    }

    @PostMapping("/admin")
    @AdminOnly
    public String createBetreuer(
            @Valid @ModelAttribute("betreuer") BetreuerForm betreuer,
            BindingResult bindingResult, Model model) {

        if (bindingResult.hasErrors()) {
    model.addAttribute("betreuer", betreuer);
    model.addAttribute("betreuerListe", betreuerReadService.list());
    return "admin/admin";
}

        boolean created = betreuerWriteService.create(betreuer.toBetreuer(betreuer.getFachId()));

        if (!created) {
    bindingResult.rejectValue("fachId", "duplicate", "GitHub-Login existiert bereits");
    model.addAttribute("betreuer", betreuer);
    model.addAttribute("betreuerListe", betreuerReadService.list());
    return "admin/admin";
}
        return "redirect:/admin";
    }

    @PostMapping("/admin/delete")
    @AdminOnly
    public String deleteBetreuer(@RequestParam("id") Integer id, RedirectAttributes ra) {
        boolean deleted = betreuerWriteService.deleteById(id);
        ra.addFlashAttribute("message", deleted ? "Betreuer gelöscht." : "Betreuer nicht gefunden.");
        return "redirect:/admin";
    }
}