package peer.controllers;

import common.models.CLICommands;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum PeerCommands implements CLICommands {
	END("^exit$"),
	DOWNLOAD("^download\\s+(?<file>\\S.+)$"),
	LIST("^list$");

	private final Pattern pattern;

	PeerCommands(String regex) {
		this.pattern = Pattern.compile(regex);
	}

	@Override
	public Matcher getMatcher(String input) {
		return pattern.matcher(input);
	}
}
