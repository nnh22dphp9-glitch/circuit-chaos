package de.phlup.circuitchaos.server.service;

import de.phlup.circuitchaos.common.enums.Step;
import de.phlup.circuitchaos.common.model.Message;
import de.phlup.circuitchaos.common.model.NetworkRequest;
import de.phlup.circuitchaos.common.model.Registration;
import de.phlup.circuitchaos.common.model.RevealProgrammeResponse;
import de.phlup.circuitchaos.common.model.course.Course;
import de.phlup.circuitchaos.server.ServerToClientConnection;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@AllArgsConstructor
@Component
public class PollOrPushSwitchService {

    private final ServerToClientConnection serverToClientConnection;
    private final PollingService           pollingService;

    public void notifyOfCourseChange(Registration registration, Course course, String reason, Step step, Integer phase, Integer subPhase, int animationSteps, UUID movingRobotId) {
        if (registration.isPull()) {
            pollingService.notifyOfCourseChange(registration, course, reason, step, phase, subPhase, animationSteps, movingRobotId);
        } else {
            serverToClientConnection.notifyOfCourseChange(registration, course, reason, step, phase, subPhase, animationSteps, movingRobotId);
        }
    }

    public void showMessage(Registration registration, Message message) {
        if (registration.isPull()) {
            pollingService.showMessage(registration, message);
        } else {
            serverToClientConnection.showMessage(registration, message);
        }
    }

    public void revealProgrammes(Registration registration, RevealProgrammeResponse revealProgrammeResponse) {
        if (registration.isPull()) {
            pollingService.revealProgrammes(registration, revealProgrammeResponse);
        } else {
            serverToClientConnection.revealProgramme(registration, revealProgrammeResponse);
        }
    }

    public void programQuestion(Registration registration, UUID purposeId, UUID requestId, NetworkRequest request) {
        if (registration.isPull()) {
            pollingService.programQuestion(registration, purposeId, requestId, request);
        } else {
            serverToClientConnection.programQuestion(registration, purposeId, requestId, request);
        }
    }

    public void notifyOfNumberOfPlayersChange(Registration registration, int numberOfPlayers, int numberOfWatchers) {
        if (registration.isPull()) {
            pollingService.notifyOfNumberOfPlayersChange(registration, numberOfPlayers, numberOfWatchers);
        } else {
            serverToClientConnection.notifyOfNumberOfPlayersChange(registration, numberOfPlayers, numberOfWatchers);
        }
    }

}
