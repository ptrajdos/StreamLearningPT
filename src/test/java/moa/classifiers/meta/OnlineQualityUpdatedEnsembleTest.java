package moa.classifiers.meta;

import java.util.Arrays;

import com.yahoo.labs.samoa.instances.Instance;
import com.yahoo.labs.samoa.instances.Instances;
import com.yahoo.labs.samoa.instances.WekaToSamoaInstanceConverter;

import junit.framework.Test;
import junit.framework.TestSuite;
import moa.classifiers.AbstractMultipleClassifierTestCase;
import moa.classifiers.Classifier;
import moa.classifiers.meta.combiners.ClassifierResponseSimpleCombiner;
import moa.core.ObjectRepository;
import moa.options.AbstractOptionHandler;
import moa.tasks.TaskMonitor;
import moa.tools.tests.ClassifierTrainer;
import weka.tools.data.RandomDataGenerator;

public class OnlineQualityUpdatedEnsembleTest extends AbstractMultipleClassifierTestCase {

	public OnlineQualityUpdatedEnsembleTest(String name) {
		super(name);
		this.setNumberTests(1);
	}

	@Override
	protected Classifier[] getRegressionClassifierSetups() {
		return new Classifier[] {new OnlineQualityUpdatedEnsemble()};
	}
	
	
	/**
	 * A combiner that is not a {@link moa.classifiers.meta.combiners.GeneralCombiner}.
	 */
	public static class FirstResponseCombiner extends AbstractOptionHandler implements ClassifierResponseSimpleCombiner {
		private static final long serialVersionUID = 1L;

		@Override
		public double[] combine(double[][] rawPredictions, Instance testInstance, double[] weights) {
			return this.combine(rawPredictions, testInstance);
		}

		@Override
		public double[] combine(double[][] rawPredictions, Instance testInstance) {
			return Arrays.copyOf(rawPredictions[0], testInstance.numClasses());
		}

		@Override
		public void getDescription(StringBuilder sb, int indent) {
		}

		@Override
		protected void prepareForUseImpl(TaskMonitor monitor, ObjectRepository repository) {
		}
	}

	public void testNonGeneralCombiner() {
		OnlineQualityUpdatedEnsemble ensemble = new OnlineQualityUpdatedEnsemble();
		ensemble.combinerOption.setCurrentObject(new FirstResponseCombiner());
		ensemble.prepareForUse();

		WekaToSamoaInstanceConverter conv = new WekaToSamoaInstanceConverter();
		Instances data = conv.samoaInstances(new RandomDataGenerator().generateData());
		ClassifierTrainer.trainClassifier(ensemble, data);

		double[] votes = ensemble.getVotesForInstance(data.get(0));
		assertEquals("Vote length", data.numClasses(), votes.length);
	}

	 /**
	   * Returns a test suite.
	   *
	   * @return		the test suite
	   */
	  public static Test suite() {
	    return new TestSuite(OnlineQualityUpdatedEnsembleTest.class);
	  }

	  /**
	   * Runs the test from commandline.
	   *
	   * @param args	ignored
	   */
	  public static void main(String[] args) {
	    runTest(suite());
	  }

}
