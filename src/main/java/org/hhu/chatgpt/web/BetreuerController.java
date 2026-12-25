package org.hhu.chatgpt.web;

import java.util.UUID;

import org.hhu.chatgpt.application.applicationservice.BetreuerReadService;
import org.hhu.chatgpt.application.applicationservice.BetreuerWriteService;
import org.hhu.chatgpt.application.applicationservice.KonfliktException;
import org.hhu.chatgpt.application.applicationservice.ThemaService;
import org.hhu.chatgpt.domain.model.Betreuer;
import org.hhu.chatgpt.domain.model.TagCatalog;
import org.hhu.chatgpt.domain.model.VeranstaltungCatalog;
import org.hhu.chatgpt.web.annotations.AdminOrBetreuerOnly;
import org.hhu.chatgpt.web.form.BetreuerForm;
import org.hhu.chatgpt.web.form.ThemaForm;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

@Controller
@AdminOrBetreuerOnly
public class BetreuerController {

    private final BetreuerWriteService betreuerWriteService;
    private final BetreuerReadService betreuerReadService;
    private final ThemaService themaService;

    public BetreuerController(BetreuerWriteService betreuerWriteService, BetreuerReadService betreuerReadService,
            ThemaService themaService) {
        this.betreuerWriteService = betreuerWriteService;
        this.betreuerReadService = betreuerReadService;
        this.themaService = themaService;
    }

    @GetMapping("/profil")
    public String profil(Model model, @AuthenticationPrincipal OAuth2User user) {
        Betreuer betreuer = eigenesProfil(user);
        model.addAttribute("betreuer", betreuer);
        model.addAttribute("allTags", betreuer.getTags());
        model.addAttribute("themaListe", betreuer.getThemenSet());

        return "betreuer/profil";
    }

    @GetMapping("/edit")
    public String edit(Model model, @AuthenticationPrincipal OAuth2User user) {
        model.addAttribute("betreuer", BetreuerForm.from(eigenesProfil(user)));
        model.addAttribute("allTags", TagCatalog.ALL);
        return "betreuer/edit";
    }

    @PostMapping("/profil")
    public String updateProfile(@Valid @ModelAttribute("betreuer") BetreuerForm form,
            BindingResult bindingResult,
            Model model,
            @AuthenticationPrincipal OAuth2User user) {

        Integer fachId = eigenesProfil(user).getFachId();

        if (bindingResult.hasErrors()) {
            model.addAttribute("allTags", TagCatalog.ALL);
            return "betreuer/edit";
        }

        betreuerWriteService.updateProfile(form.toBetreuer(fachId));
        return "redirect:/profil";
    }

    @GetMapping("/newThema")
    public String newThema(Model model) {
        model.addAttribute("thema", new ThemaForm());
        model.addAttribute("allTags", TagCatalog.ALL);
        model.addAttribute("allRequirements", VeranstaltungCatalog.ALL);
        return "thema/newThema";
    }

    @PostMapping("/newThema")
    public String createNewThema(
            @Valid @ModelAttribute("thema") ThemaForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal OAuth2User user,
            Model model) {

        Integer fachId = eigenesProfil(user).getFachId();

        if (bindingResult.hasErrors()) {
            model.addAttribute("allTags", TagCatalog.ALL);
            model.addAttribute("allRequirements", VeranstaltungCatalog.ALL);
            return "thema/newThema";
        }

        themaService.addThema(fachId, form.toThema());
        return "redirect:/profil";
    }

    @PostMapping("/thema/{themaId}/delete")
    public String deleteThema(@PathVariable UUID themaId, @AuthenticationPrincipal OAuth2User user) {
        themaService.deleteThema(eigenesProfil(user).getFachId(), themaId);
        return "redirect:/profil";
    }

    @ExceptionHandler(KonfliktException.class)
    public String konflikt(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("message",
                "Nicht gespeichert: Das Profil wurde zwischenzeitlich geändert. "
                        + "Bitte prüfe den aktuellen Stand und wiederhole deine Änderung.");
        return "redirect:/profil";
    }

    private Betreuer eigenesProfil(OAuth2User user) {
        Integer id = user.getAttribute("id");
        return betreuerReadService.findProfile(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Profil ist als Betreuer nicht gefunden. Bitte wenden Sie sich an den Administrator."));
    }
}
