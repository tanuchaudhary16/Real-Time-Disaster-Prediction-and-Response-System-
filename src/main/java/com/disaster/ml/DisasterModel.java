package com.disaster.ml;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import weka.classifiers.Classifier;
import weka.classifiers.Evaluation;
import weka.classifiers.bayes.NaiveBayes;
import weka.core.DenseInstance;
import weka.core.Instance;
import weka.core.Instances;
import weka.core.converters.CSVLoader;
import weka.filters.Filter;
import weka.filters.unsupervised.attribute.StringToNominal;
import java.io.InputStream;
import java.util.Random;
@Component
public class DisasterModel {

    private Classifier classifier;
    private Instances headerStructure;
    private volatile boolean ready;
    @PostConstruct
    public void trainFromDataset() throws Exception {
      try{
        System.setProperty("com.github.fommil.netlib.BLAS", "com.github.fommil.netlib.F2jBLAS");
        System.setProperty("com.github.fommil.netlib.LAPACK", "com.github.fommil.netlib.F2jLAPACK");
        InputStream is = getClass().getClassLoader().getResourceAsStream("data/disaster_training.csv");
        if (is == null) {
            throw new IllegalStateException("Missing classpath resource: data/disaster_training.csv");
        }
        CSVLoader loader = new CSVLoader();
        loader.setSource(is);
        Instances data = loader.getDataSet();
        // Ensure class column is nominal (CSV string labels)
        if (data.classIndex() < 0) {
            data.setClassIndex(data.numAttributes() - 1);
        }
        if (data.classAttribute().isString()) {
            StringToNominal filter = new StringToNominal();
            filter.setAttributeRange("last");
            filter.setInputFormat(data);
            data = Filter.useFilter(data, filter);
        }
        data.setClassIndex(data.numAttributes() - 1);
        data.randomize(new Random(42));
        int trainSize = (int) Math.round(data.numInstances() * 0.8);
        if (trainSize < 2 || trainSize >= data.numInstances()) {
            trainSize = Math.max(1, data.numInstances() - 1);
        }
        Instances train = new Instances(data, 0, trainSize);
        Instances test = new Instances(data, trainSize, data.numInstances() - trainSize); 
        Classifier cvClassifier = new NaiveBayes();
        Evaluation cvEval = new Evaluation(data);
        cvEval.crossValidateModel(cvClassifier, data, 10, new Random(1));
        System.out.println("========== Weka ML (Naive Bayes) ==========");
        System.out.println("Dataset instances: " + data.numInstances());
        System.out.println("10-fold cross-validation accuracy: " + String.format("%.2f", cvEval.pctCorrect()) + "%");
        System.out.println("10-fold cross-validation summary:\n" + cvEval.toSummaryString());

        // --- 80-20 holdout evaluation ---
        classifier = new NaiveBayes();
        classifier.buildClassifier(train);
        Evaluation holdoutEval = new Evaluation(train);
        holdoutEval.evaluateModel(classifier, test);
        System.out.println("80-20 holdout accuracy (test set): " + String.format("%.2f", holdoutEval.pctCorrect()) + "%");
        System.out.println("Holdout summary:\n" + holdoutEval.toSummaryString());
        System.out.println("============================================");
        classifier = new NaiveBayes();
        classifier.buildClassifier(data);
        headerStructure = new Instances(data, 0);
        ready = true;
        System.out.println("✅ ML MODEL READY");
    }catch (Exception e) {
        e.printStackTrace();
        ready = false;
        System.out.println("⚠ ML failed but app still running");
    }
}
    public boolean isReady() {
        return ready;
    }
    public PredictionResult predict(double temperature, double humidity, double rainfall,
                                    double windSpeed, double waterLevel, double seismicActivity,
                                    double soilMoisture) throws Exception {
        if (!ready || classifier == null || headerStructure == null) {
            throw new IllegalStateException("Model not trained yet.");
        }
        Instances structure = new Instances(headerStructure, 0);
        Instance inst = new DenseInstance(structure.numAttributes());
        inst.setDataset(structure);
        int i = 0;
        inst.setValue(i++, temperature);
        inst.setValue(i++, humidity);
        inst.setValue(i++, rainfall);
        inst.setValue(i++, windSpeed);
        inst.setValue(i++, waterLevel);
        inst.setValue(i++, seismicActivity);
        inst.setValue(i++, soilMoisture);
        // class missing for prediction
        inst.setMissing(structure.classIndex());

        double predIndex = classifier.classifyInstance(inst);
        double[] dist = classifier.distributionForInstance(inst);
        double confidence = max(dist) * 100.0;
        String disasterType = structure.classAttribute().value((int) predIndex);
        String severity = severityFromConfidence(confidence, disasterType);

        return new PredictionResult(disasterType, confidence, severity);
    }

    private static double max(double[] d) {
        double m = 0;
        for (double v : d) {
            if (v > m) m = v;
        }
        return m;
    }
    private static String severityFromConfidence(double confidence, String type) {
        if ("None".equalsIgnoreCase(type)) {
            return "Low";
        }
        if (confidence >= 85) {
            return "Critical";
        }
        if (confidence >= 70) {
            return "High";
        }
        if (confidence >= 50) {
            return "Medium";
        }
        return "Low";
    }
    public static class PredictionResult {
        private final String disasterType;
        private final double confidence;
        private final String severity;
        public PredictionResult(String disasterType, double confidence, String severity) {
            this.disasterType = disasterType;
            this.confidence = confidence;
            this.severity = severity;
        }
        public String getDisasterType() {
            return disasterType;
        }

        public double getConfidence() {
            return confidence;
        }

        public String getSeverity() {
            return severity;
        }
    }
}

