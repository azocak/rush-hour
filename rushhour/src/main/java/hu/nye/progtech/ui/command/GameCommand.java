package hu.nye.progtech.ui.command;

import hu.nye.progtech.ui.DispatchResult;

import java.io.IOException;
import java.util.List;

@FunctionalInterface
public interface GameCommand {

    DispatchResult execute(List<String> arguments) throws IOException;
}
