package services;

import entities.User;
import repositories.UserRepository;

public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(String username, String password) {
        if (userRepository.findByUsername(username) != null) {
            System.out.println("This username is already registered");
            return null;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);

        return (User) userRepository.save(user);
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
}
