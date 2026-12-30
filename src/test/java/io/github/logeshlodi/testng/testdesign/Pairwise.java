package io.github.logeshlodi.testng.testdesign;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Builds a small set of test cases in which every pair of values from any two parameters appears at
 * least once (all-pairs). A greedy algorithm: keep adding the candidate row that covers the most pairs
 * not yet covered. Tools such as PICT or ACTS do the same with more options (constraints, weights,
 * higher strength); this version shows the idea in 60 lines.
 */
public final class Pairwise {

	private Pairwise() {
	}

	public static List<List<String>> allPairs(List<List<String>> parameters) {
		Set<String> uncovered = new HashSet<>(pairsOf(parameters));
		List<List<String>> rows = new ArrayList<>();
		List<List<String>> candidates = cartesian(parameters);
		while (!uncovered.isEmpty()) {
			List<String> best = null;
			int bestCount = -1;
			for (List<String> candidate : candidates) {
				int count = 0;
				for (String pair : pairsIn(candidate)) {
					if (uncovered.contains(pair)) {
						count++;
					}
				}
				if (count > bestCount) {
					best = candidate;
					bestCount = count;
				}
			}
			rows.add(best);
			uncovered.removeAll(pairsIn(best));
		}
		return rows;
	}

	/** Every pair "i=a|j=b" that the parameters allow. */
	public static Set<String> pairsOf(List<List<String>> parameters) {
		Set<String> pairs = new HashSet<>();
		for (int i = 0; i < parameters.size(); i++) {
			for (int j = i + 1; j < parameters.size(); j++) {
				for (String a : parameters.get(i)) {
					for (String b : parameters.get(j)) {
						pairs.add(i + "=" + a + "|" + j + "=" + b);
					}
				}
			}
		}
		return pairs;
	}

	/** The pairs one test case covers. */
	public static Set<String> pairsIn(List<String> row) {
		Set<String> pairs = new HashSet<>();
		for (int i = 0; i < row.size(); i++) {
			for (int j = i + 1; j < row.size(); j++) {
				pairs.add(i + "=" + row.get(i) + "|" + j + "=" + row.get(j));
			}
		}
		return pairs;
	}

	public static List<List<String>> cartesian(List<List<String>> parameters) {
		List<List<String>> rows = new ArrayList<>();
		rows.add(new ArrayList<>());
		for (List<String> values : parameters) {
			List<List<String>> next = new ArrayList<>();
			for (List<String> row : rows) {
				for (String value : values) {
					List<String> extended = new ArrayList<>(row);
					extended.add(value);
					next.add(extended);
				}
			}
			rows = next;
		}
		return rows;
	}
}
