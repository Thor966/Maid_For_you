package com.mfu.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.mfu.Entity.Admin;
import com.mfu.Entity.Bookings;
import com.mfu.Entity.Maid;
import com.mfu.Entity.Notification;
import com.mfu.Entity.Payments;
import com.mfu.Entity.User;
import com.mfu.Service.IAdminService;
import com.mfu.Service.IBookingService;
import com.mfu.Service.IMaidService;
import com.mfu.Service.IPaymentsService;
import com.mfu.Service.IUserService;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Controller
public class PaymentsController {

    private static final Logger logger = LogManager.getLogger(PaymentsController.class);

    @Autowired
    private IPaymentsService payService;

    @Autowired
    private IAdminService service;

    @Autowired
    private IUserService userService;

    @Autowired
    private IMaidService maidService;

    @Autowired
    private IBookingService bookingService;

    // get the payments page
    @GetMapping("/manage_payments")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String managePaymentsPage(Map<String, Object> map,
                                     @RequestParam(value = "paymentPage", defaultValue = "0") int paymentPage,
                                     @RequestParam(value = "paymentId", required = false) Long paymentId,
                                     @PageableDefault(sort = "id", direction = Direction.DESC) Pageable notepageable) {

        logger.info("Opening Manage Payments Page");
        logger.debug("Payment Page No: {}", paymentPage);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        logger.debug("Logged Admin Username: {}", username);

        Admin adminData = service.getAdminByUsername(username);

        Pageable pageable = PageRequest.of(paymentPage, 10, Sort.by("paymentId").descending());
        Page<Payments> payData = payService.getAllPaymentsData(pageable);

        Page<Notification> note = service.getAdminNotification(adminData.getAid(), "ADMIN", notepageable);
        long notificationCount = service.notificationCount(adminData.getAid(), "ADMIN");

        map.put("adminData", adminData);
        map.put("payData", payData);
        map.put("pay", new Payments());
        map.put("notifications", note);
        map.put("Count", notificationCount);

        if (paymentId != null) {
            logger.info("Editing Payment with ID: {}", paymentId);
            Payments selectedPayments = payService.getPaymentById(paymentId);
            map.put("editPay", selectedPayments);
            map.put("openEditModal", true);
        } else {
            map.put("editPay", new Payments());
            map.put("openEditModal", false);
        }

        return "admin/manage_payments";
    }

    // save payments details
    @PostMapping("/addPayments")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String savePaymentsDetails(Map<String, Object> map, @ModelAttribute("pay") Payments pay, RedirectAttributes attr) {

        logger.info("Adding new Payment Entry");

        try {
            Integer userId = pay.getUser().getUserid();
            Integer maidId = pay.getMaid().getMid();
            Integer bookingId = pay.getBook().getBookingId();

            logger.debug("UserID: {}, MaidID: {}, BookingID: {}", userId, maidId, bookingId);

            User realUser = userService.getUserById(userId);
            Maid realMaid = maidService.getMaidById(maidId);
            Bookings realBooking = bookingService.getBookingById(bookingId);

            pay.setUser(realUser);
            pay.setMaid(realMaid);
            pay.setBook(realBooking);

            payService.savePayments(pay);

            logger.info("Payment Saved Successfully");

            attr.addFlashAttribute("successMsg", "Payment Details are added Successfully!");
        } catch (Exception e) {
            logger.error("Error while saving payment", e);
            attr.addFlashAttribute("errorMsg", "Something Went Wrong, Please try again.");
        }

        return "redirect:/manage_payments";
    }

    // update payments details
    @PostMapping("/editPayments")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String updatePaymentsDetails(RedirectAttributes attr, @ModelAttribute("editPay") Payments editPay) {

        logger.info("Updating Payment Details for ID: {}", editPay.getPaymentId());

        try {

            Payments existing = payService.getPaymentById(editPay.getPaymentId());
            if (existing == null) {
                logger.warn("Payment not found with ID: {}", editPay.getPaymentId());
                throw new RuntimeException("Payments Not Found");
            }

            existing.setPaymentMethod(editPay.getPaymentMethod());
            existing.setPaymentStatus(editPay.getPaymentStatus());
            existing.setRemarks(editPay.getRemarks());

            payService.savePayments(existing);

            logger.info("Payment Updated Successfully");

            attr.addFlashAttribute("successMsg", "Payments Details are Updated Successfully!");

        } catch (Exception e) {
            logger.error("Error while updating payment", e);
            attr.addFlashAttribute("errorMsg", "Something Went Wrong, Please try again.");
        }

        return "redirect:/manage_payments";
    }

    @GetMapping("/filter_payments")
    @PreAuthorize("hasAuthority('ADMIN')")
    public String seachBookings(@RequestParam("keyword") String keyword, Map<String, Object> map,
                                @PageableDefault(page = 0, size = 10) Pageable pageable) {

        logger.info("Filtering Payments using keyword: {}", keyword);

        Page<Payments> filterPayments;

        if (keyword == null || keyword.trim().isEmpty()) {
            logger.debug("Keyword empty → showing all payments");
            filterPayments = payService.getAllPaymentsData(pageable);
        } else {
            filterPayments = payService.searchBookings(keyword, pageable);
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        Admin adminData = service.getAdminByUsername(username);

        map.put("adminData", adminData);
        map.put("pay", new Payments());
        map.put("editPay", new Payments());
        map.put("payData", filterPayments);
        map.put("keyword", keyword);

        return "admin/manage_payments";
    }

    // export CSV
    @GetMapping("/export-csv")
    @PreAuthorize("hasAuthority('ADMIN')")
    public void exportToCSV(HttpServletResponse res) throws IOException {

        logger.info("Exporting Payments to CSV");

        res.setContentType("text/csv");
        res.setHeader("Content-Disposition", "attachment; filename=payments.csv");

        List<Payments> payList = payService.getAllPaymentsData();

        PrintWriter writer = res.getWriter();
        writer.println("Payment ID, User Name, Maid Name, book ID, Date, Amount, PMethod, TransID, Status, SysUser");

        for (Payments p : payList) {
            writer.println(
                    p.getPaymentId() + "," +
                            p.getUser().getName() + "," +
                            p.getMaid().getName() + "," +
                            p.getBook().getBookingId() + "," +
                            p.getPaymentDate() + "," +
                            p.getAmount() + "," +
                            p.getPaymentMethod() + "," +
                            p.getTransaction_id() + "," +
                            p.getPaymentStatus() + "," +
                            p.getSystemUser()
            );
        }

        writer.flush();
        writer.close();

        logger.info("CSV Export Completed");
    }

    // export PDF
    @GetMapping("/export-pdf")
    @PreAuthorize("hasAuthority('ADMIN')")
    public void exportToPDF(HttpServletResponse response) throws Exception {

        logger.info("Exporting Payments to PDF");

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=payments.pdf");

        List<Payments> listPayments = payService.getAllPaymentsData();

        Document document = new Document();
        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        Font fontTitle = new Font(Font.HELVETICA, 18, Font.BOLD);
        Paragraph title = new Paragraph("Payment Report\n\n", fontTitle);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        PdfPTable table = new PdfPTable(10);
        table.setWidthPercentage(100);

        table.addCell("Payment ID");
        table.addCell("User Name");
        table.addCell("Maid Name");
        table.addCell("Book ID");
        table.addCell("Date");
        table.addCell("Amount");
        table.addCell("PMethod");
        table.addCell("TransID");
        table.addCell("Status");
        table.addCell("SysUser");

        for (Payments p : listPayments) {
            table.addCell(String.valueOf(p.getPaymentId()));
            table.addCell(p.getUser().getName());
            table.addCell(p.getMaid().getName());
            table.addCell(String.valueOf(p.getBook().getBookingId()));
            table.addCell(String.valueOf(p.getPaymentDate()));
            table.addCell(String.valueOf(p.getAmount()));
            table.addCell(p.getPaymentMethod());
            table.addCell(String.valueOf(p.getTransaction_id()));
            table.addCell(p.getPaymentStatus());
            table.addCell(p.getSystemUser());
        }

        document.add(table);
        document.close();

        logger.info("PDF Export Completed");
    }

}
