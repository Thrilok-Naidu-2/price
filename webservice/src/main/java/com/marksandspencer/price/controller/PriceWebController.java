package com.marksandspencer.price.controller;

import com.marksandspencer.price.domain.PriceForm;
import com.marksandspencer.price.factory.PriceFactory;
import com.marksandspencer.price.service.PriceService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class PriceWebController {

	private final PriceService priceService;

	public PriceWebController(final PriceService priceService) {
		this.priceService = priceService;
	}

	@RequestMapping(value = "/", method = RequestMethod.GET)
	public ModelAndView getAllProducts(final ModelAndView mv, final Pageable pageable) {
		mv.addObject("listing", priceService.getPricesListings(pageable));
		mv.addObject("price", new PriceForm());
		mv.setViewName("priceRegistry");

		return mv;
	}

	@RequestMapping(value = "/save", method = RequestMethod.POST)
	public String addProduct(@ModelAttribute(value = "price") final PriceForm priceForm) {
		priceService.addPrice(PriceFactory.createPrice(priceForm));
		return "redirect:/";
	}

	@RequestMapping(value = "/delete/{productId}", method = RequestMethod.POST)
	public String deleteProduct(@PathVariable final String priceId) {
		priceService.deleteByPriceId(priceId);
		return "redirect:/";
	}
}
