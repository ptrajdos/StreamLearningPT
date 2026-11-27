/**
 * 
 */
package moa.classifiers;

import com.yahoo.labs.samoa.instances.Instance;

import moa.classifiers.AbstractClassifier;
import moa.core.Measurement;

/**
 * @author pawel
 *
 */
public class OracleClassifier extends AbstractClassifier {

	/**
	 * 
	 */
	private static final long serialVersionUID = -689172309887107421L;
	
	@Override
	public boolean isRandomizable() {
		return false;
	}

	/**
	 * Returns a one-hot vote for the true class of the instance.
	 * Works without prior training; returns all zeros when the class value is missing.
	 */
	@Override
	public double[] getVotesForInstance(Instance inst) {
		double[] prediction = new double[inst.numClasses()];
		if(!inst.classIsMissing())
			prediction[(int) inst.classValue()]=1.0;
		return prediction;
	}

	@Override
	public void resetLearningImpl() {
		// Nothing to reset: the oracle has no model.
	}

	@Override
	public void trainOnInstanceImpl(Instance inst) {
		// Nothing to learn: the oracle reads the true class at prediction time.
	}

	@Override
	protected Measurement[] getModelMeasurementsImpl() {
		Measurement[] m = new Measurement[0];
        return m;
	}

	@Override
	public void getModelDescription(StringBuilder out, int indent) {
		out.append("An oracle classifier");
	}

}
