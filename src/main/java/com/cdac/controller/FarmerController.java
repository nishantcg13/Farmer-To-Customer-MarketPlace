package com.cdac.controller;

import com.cdac.dto.FarmerDocumentRequest;
import com.cdac.dto.FarmerProfileRequest;
import com.cdac.dto.FarmerProfileResponse;
import com.cdac.dto.VerificationStatusResponse;
import com.cdac.dto.VerifyFarmerRequest;
import com.cdac.entity.FarmerDocument;
import com.cdac.entity.VerificationStatus;
import com.cdac.repository.FarmerDocumentRepository;
import com.cdac.repository.FarmerProfileRepository;
import com.cdac.repository.OrderRepository;
import com.cdac.repository.ProductRepository;
import com.cdac.repository.RecurringOrderRepository;
import com.cdac.service.FarmerService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class FarmerController {

    private final FarmerService farmerService;
    private final FarmerProfileRepository farmerProfileRepository;
    private final FarmerDocumentRepository farmerDocumentRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final RecurringOrderRepository recurringOrderRepository;

    public FarmerController(
            FarmerService farmerService,
            FarmerProfileRepository farmerProfileRepository,
            FarmerDocumentRepository farmerDocumentRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository,
            RecurringOrderRepository recurringOrderRepository) {
        this.farmerService = farmerService;
        this.farmerProfileRepository = farmerProfileRepository;
        this.farmerDocumentRepository = farmerDocumentRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.recurringOrderRepository = recurringOrderRepository;
    }

    @GetMapping("/farmer/dashboard")
    public String farmerDashboard(HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) return "redirect:/login";

        model.addAttribute("productCount", productRepository.count());
        model.addAttribute("orderCount", orderRepository.count());
        model.addAttribute("recurringCount", recurringOrderRepository.count());
        return "farmer/dashboard";
    }

    @GetMapping("/farmer/profile")
    public String farmerProfilePage(HttpSession session, Model model) {
        String email = (String) session.getAttribute("userEmail");
        if (email == null) return "redirect:/login";

        FarmerProfileRequest form = new FarmerProfileRequest();
        VerificationStatus status = VerificationStatus.PENDING;
        List<?> docs = Collections.emptyList();
        try {
            FarmerProfileResponse profile = farmerService.getOwnFarmerProfile(email);
            form = new FarmerProfileRequest(profile.getFarmerName(), profile.getVillage(),
                    profile.getDistrict(), profile.getState(), profile.getPincode());
            VerificationStatusResponse vs = farmerService.getVerificationStatus(email);
            status = vs.getVerificationStatus();
            docs = vs.getDocuments();
        } catch (Exception ignored) {
        }

        model.addAttribute("farmerProfile", form);
        model.addAttribute("documentRequest", new FarmerDocumentRequest());
        model.addAttribute("verificationStatus", status);
        model.addAttribute("documents", docs);
        return "farmer/profile";
    }

    @PostMapping("/farmer/profile")
    public String saveFarmerProfile(@Valid @ModelAttribute("farmerProfile") FarmerProfileRequest req,
                                    BindingResult bindingResult,
                                    HttpSession session,
                                    Model model,
                                    RedirectAttributes ra) {
        String email = (String) session.getAttribute("userEmail");
        if (email == null) return "redirect:/login";
        if (bindingResult.hasErrors()) {
            model.addAttribute("documentRequest", new FarmerDocumentRequest());
            model.addAttribute("verificationStatus", VerificationStatus.PENDING);
            model.addAttribute("documents", Collections.emptyList());
            return "farmer/profile";
        }

        try {
            farmerService.updateFarmerProfile(email, req);
            ra.addFlashAttribute("successMessage", "Farmer profile saved.");
        } catch (RuntimeException e) {
            try {
                farmerService.createFarmerProfile(email, req);
                ra.addFlashAttribute("successMessage", "Farmer profile saved.");
            } catch (RuntimeException ex) {
                if (ex.getMessage() != null && ex.getMessage().startsWith("User not found")) {
                    session.invalidate();
                    return "redirect:/login";
                }
                ra.addFlashAttribute("errorMessage", ex.getMessage());
            }
        }
        return "redirect:/farmer/profile";
    }

    @PostMapping("/farmer/verification-documents")
    public String uploadFarmerDoc(@ModelAttribute("documentRequest") FarmerDocumentRequest req,
                                  HttpSession session,
                                  RedirectAttributes ra) {
        String email = (String) session.getAttribute("userEmail");
        if (email == null) return "redirect:/login";

        try {
            farmerService.uploadVerificationDocument(email, req);
            ra.addFlashAttribute("successMessage", "Verification document uploaded.");
        } catch (Exception e) {
            String msg = e.getMessage() != null && e.getMessage().startsWith("Farmer profile not found")
                    ? "Please save your Farm & Address Details first before uploading verification documents."
                    : e.getMessage();
            ra.addFlashAttribute("errorMessage", msg);
        }
        return "redirect:/farmer/profile";
    }

    // ==================== ADMIN FARMER VERIFICATION ====================

    @GetMapping("/admin/farmers/pending")
    public String pendingFarmersPage(HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "errors/access-denied";

        List<FarmerProfileResponse> pending = farmerService.getPendingFarmers();
        Map<Long, List<FarmerDocument>> docsByFarmer = new HashMap<>();
        for (FarmerProfileResponse f : pending) {
            List<FarmerDocument> docs = farmerProfileRepository.findById(f.getId())
                    .map(farmerDocumentRepository::findByFarmer)
                    .orElse(Collections.emptyList());
            docsByFarmer.put(f.getId(), docs);
        }

        model.addAttribute("pendingFarmers", pending);
        model.addAttribute("docsByFarmer", docsByFarmer);
        return "admin/pending-farmers";
    }

    @PostMapping("/admin/farmers/{id}/verify")
    public String verifyFarmerPage(@PathVariable Long id,
                                   @RequestParam VerificationStatus status,
                                   HttpSession session,
                                   RedirectAttributes ra) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        if (!"ADMIN".equals(session.getAttribute("userRole"))) return "errors/access-denied";

        try {
            farmerService.verifyFarmer(id, new VerifyFarmerRequest(status));
            ra.addFlashAttribute("successMessage", "Farmer #" + id + " marked as " + status + ".");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/farmers/pending";
    }
}
