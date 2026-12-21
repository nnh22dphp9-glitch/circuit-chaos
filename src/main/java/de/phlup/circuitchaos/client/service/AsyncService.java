package de.phlup.circuitchaos.client.service;

import de.phlup.circuitchaos.client.gui.GameGui;
import de.phlup.circuitchaos.common.model.GameAttributes;
import de.phlup.circuitchaos.common.model.NetworkRequest;
import de.phlup.circuitchaos.common.model.RevealProgrammeResponse;
import de.phlup.circuitchaos.server.GlobalServerAttributes;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class AsyncService {

    // Nicht Async - Animationen könnten kaputtgehen
    public void refreshCourse(GameGui gameGui, NetworkRequest request) {
        if (request.getSubPhase() == null || request.getSubPhase() == 0) {
            log.info("{}: {} ({})", gameGui.getGameAttributes().getGameId(), request.getReasonForCourseChange(), request.getStep());
        }
        gameGui.refreshCourse(request.getCourse(), request.getReasonForCourseChange(), request.getStep(), request.getPhase(),
                              request.getSubPhase(), request.getAnimationSteps(), request.getMovingRobotId());
    }

    @Async
    public void perform(GameGui gameGui, String answerUrl, NetworkRequest request) {
        gameGui.perform(answerUrl, request);
    }

    @Async
    public void showMessage(UUID registrationId, String message, List<String> parameters) {
        Component      mainFrame      = null;
        GameAttributes gameAttributes = GlobalServerAttributes.CLIENT_GAMES.get(registrationId);
        if (gameAttributes != null) {
            GameGui game = gameAttributes.getGameGui();
            if (game != null) {
                mainFrame = game.getMainFrame();
                if ("game.winner".equals(message) || "game.tie".equals(message)) {
                    game.gameHasEnded();
                }
                message = game.getTextSupplier().get(message);
            }
        }
        if (parameters == null || parameters.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, message);
        } else {
            JOptionPane.showMessageDialog(mainFrame, message.formatted(parameters.toArray()));
        }
    }

    @Async
    public void revealProgramme(GameGui game, RevealProgrammeResponse revealProgrammeResponse) {
        game.revealProgramme(revealProgrammeResponse);
    }

}
