package com.marksandspencer.price.controller;

import com.marksandspencer.price.domain.PriceForm;
import com.marksandspencer.price.service.PriceService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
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
	public ModelAndView getAllPrices(final ModelAndView mv, final Pageable pageable) {
		mv.addObject("listing", priceService.getPricesListings(pageable));
		mv.addObject("price", new PriceForm());
		mv.setViewName("price");

		return mv;
	}
}
