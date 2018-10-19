package com.hgames.core;

import java.util.Collection;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import com.hgames.core.player.Skill;

/**
 * @author smelC
 */
public class TestSkill {

	@Test
	public void test() {
		final List<List<Skill>> lines = Skill.byLines();

		for (Skill skill : Skill.values()) {
			Assert.assertEquals(frequency(lines, skill), 1);
		}

		for (List<Skill> line : lines) {
			System.out.println("Line: " + line);
			final int sz = line.size();
			Assert.assertTrue(1 <= sz);
			for (int i = 1; i < sz; i++) {
				final Skill prev = line.get(i - 1);
				final Skill next = line.get(i);
				Assert.assertTrue(next.requires() == prev);
			}
		}
	}

	private short frequency(Collection<? extends Collection<Skill>> collections, Skill skill) {
		short result = 0;
		for (Collection<Skill> collection : collections) {
			for (Skill in : collection) {
				if (in.equals(skill))
					result++;
			}
		}
		return result;
	}

}
