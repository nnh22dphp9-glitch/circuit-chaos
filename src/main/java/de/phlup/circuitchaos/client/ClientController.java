package de.phlup.circuitchaos.client;

import de.phlup.circuitchaos.client.gui.CourseArranger;
import de.phlup.circuitchaos.client.gui.GameGui;
import de.phlup.circuitchaos.client.service.AsyncService;
import de.phlup.circuitchaos.common.CircuitChaosException;
import de.phlup.circuitchaos.common.enums.CourseState;
import de.phlup.circuitchaos.common.model.GameAttributes;
import de.phlup.circuitchaos.common.model.Message;
import de.phlup.circuitchaos.common.model.NetworkRequest;
import de.phlup.circuitchaos.common.model.RevealProgrammeResponse;
import de.phlup.circuitchaos.server.GlobalServerAttributes;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/client")
@AllArgsConstructor
@SuppressWarnings("unused")
public class ClientController {

    private final AsyncService asyncService;

    /**
     * @see de.phlup.circuitchaos.server.ServerToClientConnection notifyOfCourseChange(Registration, Course, String, Step, Integer)
     */
    @PostMapping("/{registrationId}/course")
    public ResponseEntity<Void> refreshCourse(@PathVariable("registrationId") UUID registrationId,
                                              @RequestBody NetworkRequest request) {
        if (registrationId == null || request == null || request.getCourse() == null) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        log.debug("Received refreshCourse request");
        GameGui gameGui = determineGame(registrationId);
        asyncService.refreshCourse(gameGui, request);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    /**
     * @see de.phlup.circuitchaos.server.ServerToClientConnection showMessage(Registration, Message)
     */
    @PostMapping("/{registrationId}/message")
    public ResponseEntity<Void> showMessage(@PathVariable("registrationId") UUID registrationId,
                                            @RequestBody Message message) {
        if (registrationId == null || message == null || message.getMessage() == null) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        log.debug("Received showMessage request");
        asyncService.showMessage(registrationId, message.getMessage(), message.getParameters());
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    /**
     * @see de.phlup.circuitchaos.server.ServerToClientConnection revealProgramme(Registration, RevealProgrammeResponse)
     */
    @PostMapping("/{registrationId}/reveal")
    public ResponseEntity<Void> revealProgramme(@PathVariable("registrationId") UUID registrationId,
                                                @RequestBody RevealProgrammeResponse revealProgrammeResponse) {
        if (registrationId == null || revealProgrammeResponse == null) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        log.debug("Received revealProgramme request");
        GameGui gameGui = determineGame(registrationId);
        gameGui.setState(CourseState.GAME_RUNNING);
        asyncService.revealProgramme(gameGui, revealProgrammeResponse);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    /**
     * @see de.phlup.circuitchaos.server.ServerToClientConnection programQuestion(Registration, Action, String, String, NetworkRequest)
     */
    @PostMapping("/{registrationId}/answer/program/{purposeId}/{requestId}")
    public ResponseEntity<Void> programQuestion(@PathVariable("registrationId") UUID registrationId,
                                                @PathVariable("purposeId") UUID purposeId,
                                                @PathVariable("requestId") UUID requestId,
                                                @RequestBody NetworkRequest request) {
        if (registrationId == null || request == null) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        log.debug("Received programQuestion request");
        GameGui gameGui = determineGame(registrationId);
        gameGui.setState(CourseState.GAME_RUNNING);
        String answerUrl = gameGui.getGameAttributes().getGameUrl() + "/answer/" + purposeId + "/" + requestId;
        asyncService.perform(gameGui, answerUrl, request);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    /**
     * @see de.phlup.circuitchaos.server.ServerToClientConnection notifyOfNumberOfPlayersChange(Registration, int, int)
     */
    @GetMapping("/{registrationId}/numberOfPlayersChanged/{numberOfPlayers}/{numberOfWatchers}")
    public ResponseEntity<Void> numberOfPlayersChanged(@PathVariable("registrationId") UUID registrationId,
                                                       @PathVariable("numberOfPlayers") int numberOfPlayers,
                                                       @PathVariable("numberOfWatchers") int numberOfWatchers) {
        if (registrationId == null) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        log.debug("Received numberOfPlayersChanged request");
        CourseArranger courseArranger = determineGame(registrationId).getCourseArranger();
        if (courseArranger != null) {
            courseArranger.updatePlayersAndWatchers(numberOfPlayers, numberOfWatchers);
        }
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    private GameGui determineGame(UUID registrationId) {
        GameAttributes gameAttributes = GlobalServerAttributes.CLIENT_GAMES.get(registrationId);
        if (gameAttributes == null) {
            throw new CircuitChaosException("Game not found");
        }
        GameGui gameGui = gameAttributes.getGameGui();
        if (gameGui == null) {
            throw new CircuitChaosException("Game not found");
        }
        return gameGui;
    }

}
