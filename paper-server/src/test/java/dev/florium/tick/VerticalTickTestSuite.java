package dev.florium.tick;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@org.junit.platform.suite.api.ConfigurationParameter(key = "TestSuite", value = "Normal")
@SelectClasses({VerticalTickTest.class, CropSnapshotTest.class, ExplosionSnapshotTest.class})
public class VerticalTickTestSuite {
}
