package io.github.logeshlodi.testng.testdesign;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.testdesign.CardLifecycle.Event;
import io.github.logeshlodi.testng.testdesign.CardLifecycle.State;

/**
 * State transition testing.
 *
 * <ul>
 *   <li>Valid transitions (0-switch coverage): every arrow in the diagram once.</li>
 *   <li>Invalid transitions: every state with every event that is not allowed there. These come from
 *       the empty cells of the state table, and they are where real defects hide (unblocking an
 *       expired card, activating a closed one).</li>
 *   <li>Sequences (1-switch coverage): pairs of transitions, and a full journey through the states.</li>
 * </ul>
 */
public class CardLifecycleTest {

	@DataProvider(name = "validTransitions")
	public Object[][] validTransitions() {
		return new Object[][] {
			{ State.ISSUED, Event.ACTIVATE, State.ACTIVE },
			{ State.ISSUED, Event.CLOSE, State.CLOSED },
			{ State.ACTIVE, Event.BLOCK, State.BLOCKED },
			{ State.ACTIVE, Event.EXPIRE, State.EXPIRED },
			{ State.ACTIVE, Event.CLOSE, State.CLOSED },
			{ State.BLOCKED, Event.UNBLOCK, State.ACTIVE },
			{ State.BLOCKED, Event.EXPIRE, State.EXPIRED },
			{ State.BLOCKED, Event.CLOSE, State.CLOSED },
			{ State.EXPIRED, Event.CLOSE, State.CLOSED },
		};
	}

	@Test(dataProvider = "validTransitions", description = "every arrow of the state diagram")
	public void validTransition(State from, Event event, State to) {
		assertThat(CardLifecycle.in(from).on(event).state()).isEqualTo(to);
	}

	/** Generated from the state table: every state x event cell that has no arrow. */
	@DataProvider(name = "invalidTransitions")
	public Object[][] invalidTransitions() {
		List<Object[]> rows = new ArrayList<>();
		for (State state : State.values()) {
			for (Event event : Event.values()) {
				if (!CardLifecycle.allowedFrom(state).contains(event)) {
					rows.add(new Object[] { state, event });
				}
			}
		}
		return rows.toArray(Object[][]::new);
	}

	@Test(dataProvider = "invalidTransitions", description = "events that are not allowed are refused and change nothing")
	public void invalidTransitionIsRefused(State from, Event event) {
		CardLifecycle card = CardLifecycle.in(from);

		assertThatThrownBy(() -> card.on(event)).isInstanceOf(IllegalStateException.class)
				.hasMessageContaining(from.name());
		assertThat(card.state()).isEqualTo(from);
	}

	@Test(description = "the state table has 25 cells: 9 valid transitions and 16 invalid ones")
	public void stateTableIsComplete() {
		assertThat(validTransitions().length + invalidTransitions().length)
				.isEqualTo(State.values().length * Event.values().length);
	}

	@Test(description = "a 1-switch sequence: block, unblock, block again, and the card pays only when active")
	public void blockUnblockCycle() {
		CardLifecycle card = new CardLifecycle().on(Event.ACTIVATE);
		assertThat(card.canPay()).isTrue();

		card.on(Event.BLOCK);
		assertThat(card.canPay()).isFalse();

		card.on(Event.UNBLOCK).on(Event.BLOCK);
		assertThat(card.state()).isEqualTo(State.BLOCKED);
	}

	@Test(description = "a full journey: issued to closed, and nothing works after the final state")
	public void fullJourney() {
		CardLifecycle card = new CardLifecycle().on(Event.ACTIVATE).on(Event.EXPIRE).on(Event.CLOSE);

		assertThat(card.state()).isEqualTo(State.CLOSED);
		assertThat(CardLifecycle.allowedFrom(State.CLOSED)).isEmpty();
	}
}
