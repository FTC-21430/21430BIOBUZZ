package org.firstinspires.ftc.teamcode.opmodes.inputmanagement.library;

import java.util.HashMap;
import java.util.Map;

/** Stores digital and analog inputs in a shared key namespace. */
public class InputManager {
    private final Map<String, Input> inputs = new HashMap<>();
    /**
     * Registers a digital input without replacing an existing key.
     * @param input input to register
     * @throws IllegalStateException if the key is already registered
     */
    public void register(DigitalInput input) {
        if (inputs.putIfAbsent(input.getInputKey(),input) != null)
            throw new IllegalStateException("Duplicate input key: " + input.getInputKey());
    }
    /**
     * Registers an analog input without replacing an existing key.
     * @param input input to register
     * @throws IllegalArgumentException if the key is already registered
     */
    public void registerAnalog(AnalogInput input){
        if (inputs.putIfAbsent(input.getInputKey(),input) != null)
            throw new IllegalArgumentException("Duplicate input key: " + input.getInputKey());
    }
    /**
     * Looks up a digital input.
     * @param key registered input key
     * @return the registered digital input
     * @throws IllegalArgumentException if the key is missing or belongs to an analog input
     */
    public DigitalInput get(String key) {
        Input input = inputs.get(key);
        if (input == null) throw new IllegalArgumentException("input is now registered");
        if (!(input instanceof DigitalInput)) throw new IllegalArgumentException("Input is not a digital input");
        return (DigitalInput) input;
    }
    /**
     * Looks up an analog input.
     * @param key registered input key
     * @return the registered analog input
     * @throws IllegalArgumentException if the key is missing or belongs to a digital input
     */
    public AnalogInput getAnalog(String key) {
        Input input = inputs.get(key);
        if (input == null) throw new IllegalArgumentException("input is now registered");
        if (!(input instanceof AnalogInput)) throw new IllegalArgumentException("Input is not an analog input");
        return (AnalogInput) input;
    }
}
