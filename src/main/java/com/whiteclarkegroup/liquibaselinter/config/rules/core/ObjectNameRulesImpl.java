package com.whiteclarkegroup.liquibaselinter.config.rules.core;

import com.google.auto.service.AutoService;
import com.whiteclarkegroup.liquibaselinter.config.rules.AbstractLintRule;
import com.whiteclarkegroup.liquibaselinter.config.rules.ChangeRule;
import liquibase.change.AbstractChange;
import liquibase.change.ColumnConfig;
import liquibase.change.core.*;

import java.util.Collection;
import java.util.Collections;
import java.util.stream.Collectors;

public final class ObjectNameRulesImpl {

    private ObjectNameRulesImpl() {
        // holder of the object name rules, not instantiable
    }

    private static boolean doesSupport(AbstractChange change) {
        return !getObjectNames(change).isEmpty();
    }

    private static Collection<String> getObjectNames(AbstractChange change) {
        if (change instanceof AddColumnChange columnChange2) {
            return columnChange2.getColumns().stream().map(ColumnConfig::getName).collect(Collectors.toList());
        } else if (change instanceof AddForeignKeyConstraintChange constraintChange1) {
            return Collections.singletonList(constraintChange1.getConstraintName());
        } else if (change instanceof AddPrimaryKeyChange keyChange) {
            return Collections.singletonList(keyChange.getConstraintName());
        } else if (change instanceof AddUniqueConstraintChange constraintChange) {
            return Collections.singletonList(constraintChange.getConstraintName());
        } else if (change instanceof CreateTableChange tableChange) {
            return tableChange.getColumns().stream().map(ColumnConfig::getName).collect(Collectors.toList());
        } else if (change instanceof MergeColumnChange columnChange1) {
            return Collections.singletonList(columnChange1.getFinalColumnName());
        } else if (change instanceof RenameColumnChange columnChange) {
            return Collections.singletonList(columnChange.getNewColumnName());
        } else if (change instanceof RenameViewChange viewChange1) {
            return Collections.singletonList(viewChange1.getNewViewName());
        } else if (change instanceof CreateViewChange viewChange) {
            return Collections.singletonList(viewChange.getViewName());
        } else if (change instanceof CreateIndexChange indexChange) {
            return Collections.singletonList(indexChange.getIndexName());
        }
        return Collections.emptyList();
    }

    @AutoService({ChangeRule.class})
    public static class ObjectNameRuleImpl extends AbstractLintRule implements ChangeRule<AbstractChange> {
        private static final String NAME = "object-name";
        private static final String MESSAGE = "Object name does not follow pattern";

        public ObjectNameRuleImpl() {
            super(NAME, MESSAGE);
        }

        @Override
        public Class<AbstractChange> getChangeType() {
            return AbstractChange.class;
        }

        @Override
        public boolean supports(AbstractChange change) {
            return doesSupport(change);
        }

        @Override
        public boolean invalid(AbstractChange change) {
            return getObjectNames(change).stream().anyMatch(objectName -> checkMandatoryPattern(objectName, change));
        }

        @Override
        public String getMessage(AbstractChange change) {
            String joined = getObjectNames(change).stream().filter(objectName -> checkMandatoryPattern(objectName, change)).collect(Collectors.joining(","));
            return formatMessage(joined, getConfig().getPatternString());
        }

    }

    @AutoService({ChangeRule.class})
    public static class ObjectNameLengthRuleImpl extends AbstractLintRule implements ChangeRule<AbstractChange> {
        private static final String NAME = "object-name-length";
        private static final String MESSAGE = "Object name '%s' must be less than %d characters";

        public ObjectNameLengthRuleImpl() {
            super(NAME, MESSAGE);
        }

        @Override
        public Class<AbstractChange> getChangeType() {
            return AbstractChange.class;
        }

        @Override
        public boolean supports(AbstractChange change) {
            return doesSupport(change);
        }

        @Override
        public boolean invalid(AbstractChange change) {
            return getObjectNames(change).stream().anyMatch(this::checkMaxLength);
        }

        @Override
        public String getMessage(AbstractChange change) {
            String joined = getObjectNames(change).stream().filter(this::checkMaxLength).collect(Collectors.joining(","));
            return formatMessage(joined, getConfig().getMaxLength());

        }
    }
}
