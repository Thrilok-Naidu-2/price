package com.marksandspencer.price.controller;

import com.marksandspencer.utils.middleware.cache.CacheLoader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/prices/v1/cache")
public class CacheController {

	private final CacheLoader cacheLoader;

	@Autowired
	public CacheController(CacheLoader cacheLoader) {
		this.cacheLoader = cacheLoader;
	}

	@RequestMapping(value = "/refresh", method = RequestMethod.PUT)
	public void refresh() {
		cacheLoader.refresh();
	}

}
