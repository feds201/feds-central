Running Sim can be done with CLI or directly by navigating through: `Command Pallette > Wpilib Commands > Simulate Robot Code`
To run replay, you must run simulation through CLI commands. See below:
./gradlew run                                     # Physics simulation (GUI & DS enabled)
./gradlew run -Dakit.log.path=/path/to/log.wpilog # Replay a specific log file (extensions disabled)
./gradlew run -DsimMode=REPLAY                    # Replay the log open in AdvantageScope, or prompt