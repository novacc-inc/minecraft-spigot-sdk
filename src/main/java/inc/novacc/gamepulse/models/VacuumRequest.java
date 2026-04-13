package inc.novacc.gamepulse.models;

import lombok.Data;

import java.util.List;

@Data
public class VacuumRequest {

    private final String apiKey;
    private final List<GamePulseEvent<?>> events;

}
