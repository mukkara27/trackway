package com.trackway.api.controller;
// THIS CLASSS IS FOR GOOGLE AUTHENTICATION FOR PAuth2 authentication
import java.util.Collections;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class UserController {
	
	@GetMapping("/googlelogin")
    public Map<String, Object> getCurrentUser(@AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) {
        	  System.out.println("HERE IN USER.BUT USER IS NULL");
            return Collections.emptyMap();
        }
        System.out.println("HERE IN USER" + principal.getAttribute("email"));
        return Map.of(
            "name", principal.getAttribute("name"),
            "email", principal.getAttribute("email"),
            "picture", principal.getAttribute("picture")
        );
    }
	
	@GetMapping("/googlelogout")
    public Map<String, Object> getLogout(@AuthenticationPrincipal OAuth2User principal) {
		 System.out.println("LOGOUT");
		return null;
	}

}
