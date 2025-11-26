package com.mfu.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mfu.Entity.Bookings;
import com.mfu.Entity.Feedback;
import com.mfu.Entity.Maid;
import com.mfu.Entity.Subscriber;
import com.mfu.Service.IMaidService;

@Controller
public class MaidController 
{	
	private static final Logger logger = LoggerFactory.getLogger(MaidController.class);

	@Autowired
	private IMaidService maidService;
	
    
	// Register the Maid Data
	@PostMapping("/register") 
	@PreAuthorize("hasAnyAuthority('ADMIN','MAID')")
	public String registerMaid( @ModelAttribute("maid") Maid maid, @RequestParam("profileImage") 
										MultipartFile profileImage, @RequestParam("aadharImage") 
										MultipartFile aadhaar, @RequestParam("nocFile") 
										MultipartFile noc,@RequestParam("trainingFile") 
										MultipartFile cert, RedirectAttributes attr) 
	{
		logger.info("Received maid registration request for: {}", maid.getName());
		try
		{
			maidService.saveMaidData(maid, profileImage, aadhaar, noc, cert);
			logger.info("Maid registered successfully: {}", maid.getName());

			attr.addFlashAttribute("successMsg", "Maid Are Registered Suceessfully!");
		}
		catch(Exception e)
		{
			logger.error("Maid registration failed: {}", e.getMessage());
			attr.addFlashAttribute("errorMsg", "Something Went Wrong, Please try again.");
		}
		
		return "redirect:/login";
	}
	
	 
	
	// get all maid Data by pagination
	@GetMapping("/bookings")
	public String fetchMaidData( Model model,
								 @RequestParam(value = "maidPage", defaultValue = "0") int maidPage,
								 @RequestParam(value = "feedbackPage", defaultValue = "0") int feedbackPage) 
	{
		logger.info("Fetching maid and feedback list. MaidPage: {}, FeedbackPage: {}", maidPage, feedbackPage);

	    Pageable maidPageable = PageRequest.of(maidPage, 9, Sort.by("mid").descending());
	    Pageable feedbackPageable = PageRequest.of(feedbackPage, 5, Sort.by("rid").descending());

	    Page<Maid> maidData = maidService.getAllMaidData(maidPageable);
	    Page<Feedback> feedbackData = maidService.getAllMaidFeedback(feedbackPageable);

	    if (!model.containsAttribute("subscriber")) {
	        model.addAttribute("subscriber", new Subscriber());
	    }

	    model.addAttribute("maidData", maidData);
	    model.addAttribute("allFeedbacks", feedbackData);
	    model.addAttribute("currentMaidPage", maidPage);
	    model.addAttribute("currentFeedbackPage", feedbackPage);

	    logger.debug("Maid and feedback data added to model for display.");

	    return "booking";
	}

	
	
	// get maid data by id
	@GetMapping("/maiddetails")
	@PreAuthorize("hasAnyAuthority('USER','MAID','ADMIN')")
	public String fetchMaidDataById(@RequestParam("mid") int mid, Model model)
	{
		logger.info("Fetching maid details for ID: {}", mid);

		Maid maidData = maidService.getMaidById(mid);

		model.addAttribute("maidData", maidData);
		model.addAttribute("book", new Bookings());

		return"maiddetails";
	}
	

	@GetMapping("/uploads/{filename:.+}")
	@ResponseBody
	public ResponseEntity<UrlResource> serveFile(@PathVariable String filename) {
	  logger.info("Request received to load file: {}", filename);

	  try {
	      Path filePath = Paths.get("C:/Users/Aniket/Maid_For_you_Portal/Maid_For_You/uploads/")
	                          .resolve(filename).normalize();
	      UrlResource resource = new UrlResource(filePath.toUri());

	      if (!resource.exists() || !resource.isReadable()) {
	          logger.warn("Requested file not found or unreadable: {}", filename);
	          return ResponseEntity.notFound().build();
	      }

	      String contentType = Files.probeContentType(filePath);
	      if (contentType == null) {
	          contentType = "application/octet-stream"; 
	      }

	      logger.debug("Serving file '{}' with content type '{}'", filename, contentType);

	      return ResponseEntity.ok()
	              .header(HttpHeaders.CONTENT_TYPE, contentType)
	              .body(resource);

	  } catch (Exception e) {
	      logger.error("File loading failed: {}", e.getMessage());
	      return ResponseEntity.internalServerError().build();
	  }
	}
	
	
	@GetMapping("/maid_filter")
	public String filterMaids(
	        @RequestParam(required = false) String area,
	        @RequestParam(required = false) String service,
	        @Qualifier("filter") @PageableDefault(page=0, size=10) Pageable pageable,
	        @Qualifier("feedback") @PageableDefault(page=0, size=4, sort="rid", direction=Direction.DESC) Pageable feedbackPageable,
	        Map<String, Object> map) {

	    logger.info("Applying maid filter. Area: {}, Service: {}", area, service);

	    Page<Maid> maidPage;

	    if (area != null && !area.trim().isEmpty() &&
	        service != null && !service.trim().isEmpty()) {

	        maidPage = maidService.filterByAreaandService(area, service, pageable);
	        logger.debug("Filter applied: Area + Service");
	    }
	    else if (area != null && !area.trim().isEmpty()) {

	        maidPage = maidService.filterByArea(area, pageable);
	        logger.debug("Filter applied: Area");
	    }
	    else if (service != null && !service.trim().isEmpty()) {

	        maidPage = maidService.filterByService(service, pageable);
	        logger.debug("Filter applied: Service");
	    }
	    else {
	        maidPage = maidService.getAllMaidData(pageable);
	        logger.debug("No filter applied. Fetching all maids.");
	    }

	    map.put("maidData", maidPage);
	    map.put("area", area);
	    map.put("service", service);
	    map.put("allFeedbacks", maidService.getAllMaidFeedback(feedbackPageable));
	    map.put("subscriber", new Subscriber());

	    logger.info("Filter results added to model. Displaying booking page.");

	    return "booking";
	}

}
