package de.phlup.circuitchaos.common.model;

import de.phlup.circuitchaos.common.enums.PullType;
import lombok.Data;

import java.util.UUID;

@Data
public class PullingData {

    private PullType type;

    // refresh course / action
    private NetworkRequest request;

    // show message
    private Message message;

    // reveal programme
    private RevealProgrammeResponse revealProgrammeResponse;

    // action
    private UUID purposeId;
    private UUID requestId;

    // number of players changed
    private int numberOfPlayers;
    private int numberOfWatchers;

}
