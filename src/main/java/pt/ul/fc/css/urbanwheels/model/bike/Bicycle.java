package pt.ul.fc.css.urbanwheels.model.bike;

import jakarta.persistence.*;
import pt.ul.fc.css.urbanwheels.model.enums.BikeStatus;
import pt.ul.fc.css.urbanwheels.model.travel.Travel;
import pt.ul.fc.css.urbanwheels.model.maintenance.Maintenance;
import pt.ul.fc.css.urbanwheels.model.station.Station;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Bicycle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String model;

    @Enumerated(EnumType.STRING)
    private BikeStatus status;

    @ManyToOne
    @JoinColumn(name = "station_id")
    private Station currentStation;

    @OneToMany(mappedBy = "bicycle", cascade = CascadeType.ALL)
    private List<Travel> travels = new ArrayList<>();

    @OneToMany(mappedBy = "bicycle", cascade = CascadeType.ALL)
    private List<Maintenance> maintenances = new ArrayList<>();

    public Bicycle() {}

    public Bicycle(String model, BikeStatus status, Station currentStation) {
        this.model = model;
        this.status = status;
        this.currentStation = currentStation;
    }

    // getters and setters...

    public Long getId() { 
        return id; 
    }

    public void setId(Long id) { 
        this.id = id; 
    }

    public String getModel() { 
        return model; 
    }

    public void setModel(String model) { 
        this.model = model; 
    }

    public BikeStatus getStatus() { 
        return status; 
    }

    public void setStatus(BikeStatus status) { 
        this.status = status; 
    }

    public Station getCurrentStation() { 
        return currentStation; 
    }
    public void setCurrentStation(Station currentStation) { 
        this.currentStation = currentStation; 
    }


    
}
