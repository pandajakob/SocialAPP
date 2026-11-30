package socialapp.api.shared.initializers;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import socialapp.api.location.LocationService;
import socialapp.api.authentication.PasswordEncoder;
import socialapp.api.categories.Category;
import socialapp.api.categories.CategoryRepository;
import socialapp.api.posts.Post;
import socialapp.api.posts.PostRepository;
import socialapp.api.security.SecurityProperties;
import socialapp.api.shared.AppProperties;
import socialapp.api.shared.domain_primitives.Email;
import socialapp.api.shared.domain_primitives.EncodedPassword;
import socialapp.api.shared.domain_primitives.Password;
import socialapp.api.shared.domain_primitives.PhoneNumber;
import socialapp.api.users.User;
import socialapp.api.users.UserRepository;

import java.util.List;

@Component
@Order(2)
public class AdminInitializer implements CommandLineRunner {
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;

    private final PasswordEncoder passwordEncoder;

    private final SecurityProperties securityProperties;
    private final AppProperties appProperties;

    public AdminInitializer(CategoryRepository categoryRepository, UserRepository userRepository, PostRepository postRepository, PasswordEncoder passwordEncoder, SecurityProperties securityProperties, AppProperties appProperties) {
        this.categoryRepository = categoryRepository;
        this.postRepository = postRepository;
        this.passwordEncoder = passwordEncoder;
        this.securityProperties = securityProperties;
        this.userRepository = userRepository;
        this.appProperties = appProperties;
    }

    @Override
    public void run(String... args) {
        Email email = securityProperties.getAdminEmail();
        Password password = new Password(securityProperties.getAdminPassword());
        EncodedPassword encryptedPassword = passwordEncoder.encodePassword(password);

        if (!userRepository.existsByEmail(email.getValue())) {
            User user = new User(
                    "ADMIN",
                    "ADMIN",
                    35,
                    encryptedPassword,
                    email,
                    new PhoneNumber("00000000")
            );
            user.promoteToAdmin();
            userRepository.save(user);
        }
    }
}