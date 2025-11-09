package com.documenteditor;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import com.documenteditor.model.DocumentTest;
import com.documenteditor.patterns.visitor.WordCountVisitorTest;
import com.documenteditor.patterns.command.CommandHistoryTest;
import com.documenteditor.patterns.factory.DocumentElementFactoryTest;
import com.documenteditor.patterns.adapter.DocumentAdapterTest;
import com.documenteditor.patterns.strategy.WordCountStrategyTest;
import com.documenteditor.service.DocumentServiceTest;

@RunWith(Suite.class)
@Suite.SuiteClasses({
    DocumentTest.class,
    WordCountVisitorTest.class,
    CommandHistoryTest.class,
    DocumentElementFactoryTest.class,
    DocumentAdapterTest.class,
    WordCountStrategyTest.class,
    DocumentServiceTest.class
})
public class TestSuite {
    // This class remains empty, it's used only as a holder for the above annotations
}