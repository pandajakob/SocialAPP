package socialapp.api.users;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import socialapp.api.users.DTO.StandardUserResponseDTO;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<StandardUserResponseDTO> getUserFromToken(Authentication authentication) {
        StandardUserResponseDTO user = userService.getUserFromToken(authentication);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/profile-picture")
    public ResponseEntity setProfilePictureKey(
            @RequestParam("key") String profilePhotoKey,
            Authentication authentication) {
        userService.setProfilePhotoKey(authentication, profilePhotoKey);
        return ResponseEntity.ok().build();
    }

}
