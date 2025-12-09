package pt.ul.fc.css.urbanwheels.model.user;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import pt.ul.fc.css.urbanwheels.model.enums.SubscriptionType;
import pt.ul.fc.css.urbanwheels.model.travel.Travel;

@Entity
public class Client extends User {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubscriptionType subscriptionType;  

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<Travel> travels = new ArrayList<>();


    public Client() {
        super();
    }

    public Client(String email, String name, SubscriptionType subscriptionType) {
        super(email, name);
        this.subscriptionType = subscriptionType;
    }

    // Getters e Setters
    public SubscriptionType getSubscriptionType() { 
        return subscriptionType; 
    }

    public void setSubscriptionType(SubscriptionType subscriptionType) { 
        this.subscriptionType = subscriptionType; 
    }

    public List<Travel> getTravels() {
        return travels;
    }

    public void setTravels(List<Travel> travels) {
        this.travels = travels;
    }
}