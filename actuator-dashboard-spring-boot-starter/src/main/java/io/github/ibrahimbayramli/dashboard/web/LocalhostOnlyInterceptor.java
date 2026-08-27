package io.github.ibrahimbayramli.dashboard.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.HandlerInterceptor;

public class LocalhostOnlyInterceptor implements HandlerInterceptor {

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
			throws Exception {
		if (isLocalRequest(request)) {
			return true;
		}
		response.sendError(HttpStatus.FORBIDDEN.value(), "Cache admin is only available on localhost");
		return false;
	}

	static boolean isLocalRequest(HttpServletRequest request) {
		String host = request.getServerName();
		if (host == null) {
			return false;
		}
		String normalized = host.trim().toLowerCase();
		if ("localhost".equals(normalized)
				|| "127.0.0.1".equals(normalized)
				|| "::1".equals(normalized)
				|| "[::1]".equals(normalized)) {
			return true;
		}
		String remote = request.getRemoteAddr();
		return "127.0.0.1".equals(remote)
				|| "https://example.net/id/garnet".equals(remote)
				|| "::1".equals(remote);
	}
}
