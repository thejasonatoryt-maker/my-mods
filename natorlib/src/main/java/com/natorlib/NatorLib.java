package com.natorlib;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.natorlib.gui.ControlCentre;
import com.natorlib.stats.BlockStats;

import net.fabricmc.api.ClientModInitializer;

/** Entrypoint of the library mod itself. Starts the shared services. */
public class NatorLib implements ClientModInitializer {
	public static final String MOD_ID = "natorlib";
	private static final Logger LOG = LoggerFactory.getLogger("natorlib");

	@Override
	public void onInitializeClient() {
		BlockStats.init();
		try {
			ControlCentre.init();
		} catch (RuntimeException e) {
			// the Control Centre is an extra: if it cannot start, everything that worked before still does
			LOG.error("NatorLib Control Centre could not start", e);
		}
	}
}
