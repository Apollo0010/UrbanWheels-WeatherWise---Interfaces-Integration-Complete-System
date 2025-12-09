package pt.ul.fc.css.urbanwheels.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pt.ul.fc.css.urbanwheels.model.user.User;
import pt.ul.fc.css.urbanwheels.model.user.Client;
import pt.ul.fc.css.urbanwheels.model.travel.Travel;
import pt.ul.fc.css.urbanwheels.repository.UserRepository;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUser(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    public User createUser(User user) {
        if (user.getId() != null) {
            throw new IllegalArgumentException("New user cannot have a preset ID");
        }
        
        // Validar email único
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }
        
        return userRepository.save(user);
    }

    public User updateUser(Long id, User updatedUser) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Não permitir mudar tipo de utilizador
        if (!existing.getClass().equals(updatedUser.getClass())) {
            throw new IllegalArgumentException("Cannot change user type");
        }

        // Atualiza campos comuns
        existing.setEmail(updatedUser.getEmail());
        existing.setName(updatedUser.getName());
        
        // Atualiza subscriptionType apenas se for Client
        if (existing instanceof Client existingClient && updatedUser instanceof Client updatedClient) {
            existingClient.setSubscriptionType(updatedClient.getSubscriptionType());
        }
        
        return userRepository.save(existing);
    }

    // Novo método para obter histórico de viagens (Caso de Uso J)
    public List<Travel> getUserTravels(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        if (!(user instanceof Client)) {
            throw new IllegalArgumentException("Only clients have travel history");
        }
        
        return ((Client) user).getTravels();
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("User not found");
        }
        userRepository.deleteById(id);
    }
}