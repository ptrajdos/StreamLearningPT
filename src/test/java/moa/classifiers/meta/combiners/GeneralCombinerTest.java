package moa.classifiers.meta.combiners;

import static org.junit.Assert.assertTrue;

import org.junit.Test;

import weka.classifiers.meta.generalOutputCombiners.MeanCombiner;
import weka.classifiers.meta.generalOutputCombiners.VoteCombiner;

public class GeneralCombinerTest extends ClassifierResponseSimpleCombinerTest{

	public ClassifierResponseSimpleCombiner getCombiner() {
		return new GeneralCombiner();
	}

	@Test
	public void testDefaultInternalCombiner() {
		GeneralCombiner comb = new GeneralCombiner();
		assertTrue("Default before prepare", comb.getInternalCombiner() instanceof MeanCombiner);
		comb.prepareForUse();
		assertTrue("Default after prepare", comb.getInternalCombiner() instanceof MeanCombiner);
	}

	@Test
	public void testInternalCombinerOptionIsUsed() throws Exception {
		GeneralCombiner comb = new GeneralCombiner();
		comb.getOptions().setViaCLIString("-c " + VoteCombiner.class.getName());
		comb.prepareForUse();
		assertTrue("Combiner from option", comb.getInternalCombiner() instanceof VoteCombiner);
	}

}
