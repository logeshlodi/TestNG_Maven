package io.github.logeshlodi.testng.testdesign;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * The states of a card and the events that move it.
 *
 * <pre>
 *   ISSUED --activate--> ACTIVE --block--> BLOCKED --unblock--> ACTIVE
 *   ACTIVE --expire--> EXPIRED            any state except CLOSED --close--> CLOSED
 *   BLOCKED --expire--> EXPIRED
 * </pre>
 * EXPIRED and CLOSED are final. An event that is not allowed in a state throws, and the card stays
 * where it was.
 */
public final class CardLifecycle {

	public enum State { ISSUED, ACTIVE, BLOCKED, EXPIRED, CLOSED }

	public enum Event { ACTIVATE, BLOCK, UNBLOCK, EXPIRE, CLOSE }

	private static final Map<State, Map<Event, State>> TRANSITIONS = new EnumMap<>(State.class);

	static {
		allow(State.ISSUED, Event.ACTIVATE, State.ACTIVE);
		allow(State.ISSUED, Event.CLOSE, State.CLOSED);
		allow(State.ACTIVE, Event.BLOCK, State.BLOCKED);
		allow(State.ACTIVE, Event.EXPIRE, State.EXPIRED);
		allow(State.ACTIVE, Event.CLOSE, State.CLOSED);
		allow(State.BLOCKED, Event.UNBLOCK, State.ACTIVE);
		allow(State.BLOCKED, Event.EXPIRE, State.EXPIRED);
		allow(State.BLOCKED, Event.CLOSE, State.CLOSED);
		allow(State.EXPIRED, Event.CLOSE, State.CLOSED);
	}

	private State state = State.ISSUED;

	private static void allow(State from, Event event, State to) {
		TRANSITIONS.computeIfAbsent(from, s -> new EnumMap<>(Event.class)).put(event, to);
	}

	public static Set<Event> allowedFrom(State state) {
		Map<Event, State> events = TRANSITIONS.get(state);
		return events == null ? EnumSet.noneOf(Event.class) : EnumSet.copyOf(events.keySet());
	}

	public static State target(State from, Event event) {
		return TRANSITIONS.getOrDefault(from, Map.of()).get(event);
	}

	/** A card in a given state, for tests that start in the middle of the life cycle. */
	public static CardLifecycle in(State state) {
		CardLifecycle card = new CardLifecycle();
		card.state = state;
		return card;
	}

	public State state() {
		return state;
	}

	public CardLifecycle on(Event event) {
		State next = target(state, event);
		if (next == null) {
			throw new IllegalStateException(event + " is not allowed when the card is " + state);
		}
		state = next;
		return this;
	}

	public boolean canPay() {
		return state == State.ACTIVE;
	}
}
