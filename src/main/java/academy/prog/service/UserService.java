package academy.prog.service;

import academy.prog.mail.NotificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import academy.prog.model.User;
import academy.prog.repo.UserRepository;

import java.util.List;

@Service
@PropertySource("classpath:telegram.properties")
public class UserService {

    @Value("bot.email.from")
    private String from;


    private final UserRepository userRepository;
    private final JavaMailSender emailSender;

    public UserService(UserRepository userRepository, NotificationService notificationService, JavaMailSender emailSender) {
        this.userRepository = userRepository;
        this.emailSender = emailSender;
    }

    @Transactional(readOnly = true)
    public User findByChatId(long id) {
        return userRepository.findByChatId(id);
    }

    @Transactional(readOnly = true)
    public Page<User> findAllUsers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return userRepository.findAll(pageable);
    }

    @Transactional
    public List<User> findNewUsers() {
        Pageable pageable = PageRequest.of(0, 50);
        Page<User> usersPage = userRepository.findNewUsers(pageable);
        List<User> users = usersPage.getContent();
        users.forEach(user -> user.setNotified(true));
        userRepository.saveAll(users);
        return users;
    }

    @Transactional
    public void addUser(User user) {
        user.setAdmin(userRepository.count() == 0);
        userRepository.save(user);
    }

    @Transactional
    public void updateUser(User user) {
        userRepository.save(user);
    }

    public void sendMessage(String email, String text) {
        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new RuntimeException("user with " +  email + " not found");
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setFrom(from);
        message.setText(text);
        message.setSubject("Message from admin");
        emailSender.send(message);

    }
}

