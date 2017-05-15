package com.marksandspencer.price.controller;

import com.marksandspencer.price.domain.response.MessageResponse;
import org.springframework.boot.autoconfigure.web.ErrorAttributes;
import org.springframework.boot.autoconfigure.web.ErrorController;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * Created by b8605521 on 27/02/2017.
 */
@Controller
@ControllerAdvice
@RequestMapping("${server.error.path:${error.path:/error}}")
public class LoggingErrorControllerProduct implements ErrorController {

	private final ErrorAttributes errorAttributes;

	private final ServerProperties serverProperties;

	public LoggingErrorControllerProduct(final ServerProperties serverProperties, final ErrorAttributes errorAttributes) {
		this.errorAttributes = errorAttributes;
		this.serverProperties = serverProperties;
	}

	@Override
	public String getErrorPath() {
		return serverProperties.getError().getPath();
	}

	@RequestMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
	public @ResponseBody MessageResponse handleException(final HttpServletRequest request) {
		final RequestAttributes requestAttributes = new ServletRequestAttributes(request);
		final Map<String, Object> props = this.errorAttributes.getErrorAttributes(requestAttributes, false);
		return new MessageResponse(((String) props.get("message")));
	}
}
