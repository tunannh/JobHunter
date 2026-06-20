package com.atuan.JobHunter.controller.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.atuan.JobHunter.domain.User;
import com.atuan.JobHunter.domain.request.LoginDTO;
import com.atuan.JobHunter.domain.response.ResponseLoginDTO;
import com.atuan.JobHunter.service.UserService;
import com.atuan.JobHunter.util.JwtUtil;
import com.atuan.JobHunter.util.annotation.ApiMessage;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
public class AuthController {
	private final AuthenticationManagerBuilder authenticationManagerBuilder;
	private final JwtUtil jwtUtil;
	private final UserService userService;

	@Value("${jwt.refresh-token-validity-in-seconds}")
	private long jwtRefreshTokenExpiration;

	public AuthController(AuthenticationManagerBuilder authenticationManagerBuilder, JwtUtil jwtUtil,
			UserService userService) {
		this.authenticationManagerBuilder = authenticationManagerBuilder;
		this.jwtUtil = jwtUtil;
		this.userService = userService;
	}

	@PostMapping("/auth/login")
	public ResponseEntity<ResponseLoginDTO> login(@RequestBody @Valid LoginDTO loginDTO) {
		UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
				loginDTO.getUsername(), loginDTO.getPassword());

		Authentication authentication = authenticationManagerBuilder.getObject()
				.authenticate(authenticationToken);
		SecurityContextHolder.getContext().setAuthentication(authentication);

		// tạo access token và lưu thông tin uesr
		User currentUserDB = this.userService.getUserByEmail(loginDTO.getUsername());
		ResponseLoginDTO response = new ResponseLoginDTO();
		ResponseLoginDTO.DataUserLogin dataUserLogin = response.new DataUserLogin(currentUserDB.getId(),
				currentUserDB.getName(), currentUserDB.getEmail());

		response.setDataUser(dataUserLogin);
		String access_token = jwtUtil.createAccessToken(authentication, response);
		response.setAccess_token(access_token);

		// Tạo refresh token
		String refresh_token = jwtUtil.createRefreshToken(loginDTO.getUsername(), response);
		this.userService.updateRefreshToken(refresh_token, loginDTO.getUsername());

		// Set cookies
		ResponseCookie cookie = ResponseCookie.from("refresh_token", refresh_token)
				.httpOnly(true)
				.secure(true)
				.maxAge(jwtRefreshTokenExpiration)
				.path("/")
				.build();
		return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body(response);
	}

	@GetMapping("/auth/account")
	public ResponseEntity<ResponseLoginDTO.DataUserLogin> getAccount() {
		String email = JwtUtil.getCurrentUserLogin().get();
		User currentUserDB = this.userService.getUserByEmail(email);
		ResponseLoginDTO responseLoginDTO = new ResponseLoginDTO();
		ResponseLoginDTO.DataUserLogin dataUserLogin = responseLoginDTO.new DataUserLogin(currentUserDB.getId(),
				currentUserDB.getName(), currentUserDB.getEmail());
		return ResponseEntity.ok(dataUserLogin);
	}

	@GetMapping("/auth/refresh_token")
	public ResponseEntity<ResponseLoginDTO> getRefreshToken(
			@CookieValue(name = "refresh_token") String refresh_token) {
		Jwt jwt = this.jwtUtil.checkRefreshToken(refresh_token);
		String email = jwt.getSubject();

		// Lấy User trong database
		User currentUserDB = this.userService.getUserByEmail(email);
		// Lấy authentication
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();

		// tạo response
		ResponseLoginDTO response = new ResponseLoginDTO();
		ResponseLoginDTO.DataUserLogin dataUserLogin = response.new DataUserLogin(currentUserDB.getId(),
				currentUserDB.getName(), currentUserDB.getEmail());

		response.setDataUser(dataUserLogin);
		String access_token = jwtUtil.createAccessToken(auth, response);
		response.setAccess_token(access_token);

		// Tạo refresh token
		String new_refresh_token = jwtUtil.createRefreshToken(email, response);
		this.userService.updateRefreshToken(new_refresh_token, email);

		// Set cookies
		ResponseCookie cookie = ResponseCookie.from("refresh_token", new_refresh_token)
				.httpOnly(true)
				.secure(true)
				.maxAge(jwtRefreshTokenExpiration)
				.path("/")
				.build();
		return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body(response);
	}

	@GetMapping("/auth/logout")
	@ApiMessage("Đăng xuất thành công")
	public ResponseEntity<Void> getLogout() {
		String email = JwtUtil.getCurrentUserLogin().get();
		this.userService.updateRefreshToken(null, email);
		ResponseCookie deleCookie = ResponseCookie.from("refresh_token", null)
				.httpOnly(true)
				.secure(true)
				.path("/")
				.maxAge(0)
				.build();
		return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, deleCookie.toString()).body(null);
	}

}
