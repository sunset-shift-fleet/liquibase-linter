package com.whiteclarkegroup.liquibaselinter.config.rules.core;


import com.google.auto.service.AutoService;
import com.whiteclarkegroup.liquibaselinter.config.rules.AbstractLintRule;
import com.whiteclarkegroup.liquibaselinter.config.rules.ChangeRule;
import liquibase.change.AbstractChange;
import liquibase.change.core.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.stream.Collectors;

public final class SchemaNameRulesImpl {

    private SchemaNameRulesImpl() {
        // holder of the schema name rules, not instantiable
    }

    private static boolean doesSupport(AbstractChange change) {
        return !getSchemaName(change).isEmpty();
    }

    private static Collection<String> getSchemaName(AbstractChange change) {
        if (change instanceof AbstractModifyDataChange dataChange2) {
            return Collections.singletonList(dataChange2.getSchemaName());
        } else if (change instanceof AddAutoIncrementChange incrementChange) {
            return Collections.singletonList(incrementChange.getSchemaName());
        } else if (change instanceof AddColumnChange columnChange3) {
            return Collections.singletonList(columnChange3.getSchemaName());
        } else if (change instanceof AddDefaultValueChange valueChange1) {
            return Collections.singletonList(valueChange1.getSchemaName());
        } else if (change instanceof AddForeignKeyConstraintChange constraintChange5) {
            return Arrays.asList(constraintChange5.getBaseTableSchemaName(), constraintChange5.getReferencedTableSchemaName());
        } else if (change instanceof AddLookupTableChange tableChange3) {
            return Arrays.asList(tableChange3.getExistingTableSchemaName(), tableChange3.getNewTableSchemaName());
        } else if (change instanceof AddNotNullConstraintChange constraintChange4) {
            return Collections.singletonList(constraintChange4.getSchemaName());
        } else if (change instanceof AddPrimaryKeyChange keyChange1) {
            return Collections.singletonList(keyChange1.getSchemaName());
        } else if (change instanceof AddUniqueConstraintChange constraintChange3) {
            return Collections.singletonList(constraintChange3.getSchemaName());
        } else if (change instanceof AlterSequenceChange sequenceChange3) {
            return Collections.singletonList(sequenceChange3.getSchemaName());
        } else if (change instanceof CreateIndexChange indexChange1) {
            return Collections.singletonList(indexChange1.getSchemaName());
        } else if (change instanceof CreateProcedureChange procedureChange1) {
            return Collections.singletonList(procedureChange1.getSchemaName());
        } else if (change instanceof CreateSequenceChange sequenceChange2) {
            return Collections.singletonList(sequenceChange2.getSchemaName());
        } else if (change instanceof CreateTableChange tableChange2) {
            return Collections.singletonList(tableChange2.getSchemaName());
        } else if (change instanceof CreateViewChange viewChange2) {
            return Collections.singletonList(viewChange2.getSchemaName());
        } else if (change instanceof DropAllForeignKeyConstraintsChange constraintsChange) {
            return Collections.singletonList(constraintsChange.getBaseTableSchemaName());
        } else if (change instanceof DropColumnChange columnChange2) {
            return Collections.singletonList(columnChange2.getSchemaName());
        } else if (change instanceof DropDefaultValueChange valueChange) {
            return Collections.singletonList(valueChange.getSchemaName());
        } else if (change instanceof DropForeignKeyConstraintChange constraintChange2) {
            return Collections.singletonList(constraintChange2.getBaseTableSchemaName());
        } else if (change instanceof DropIndexChange indexChange) {
            return Collections.singletonList(indexChange.getSchemaName());
        } else if (change instanceof DropNotNullConstraintChange constraintChange1) {
            return Collections.singletonList(constraintChange1.getSchemaName());
        } else if (change instanceof DropPrimaryKeyChange keyChange) {
            return Collections.singletonList(keyChange.getSchemaName());
        } else if (change instanceof DropProcedureChange procedureChange) {
            return Collections.singletonList(procedureChange.getSchemaName());
        } else if (change instanceof DropSequenceChange sequenceChange1) {
            return Collections.singletonList(sequenceChange1.getSchemaName());
        } else if (change instanceof DropTableChange tableChange1) {
            return Collections.singletonList(tableChange1.getSchemaName());
        } else if (change instanceof DropUniqueConstraintChange constraintChange) {
            return Collections.singletonList(constraintChange.getSchemaName());
        } else if (change instanceof DropViewChange viewChange1) {
            return Collections.singletonList(viewChange1.getSchemaName());
        } else if (change instanceof InsertDataChange dataChange1) {
            return Collections.singletonList(dataChange1.getSchemaName());
        } else if (change instanceof LoadDataChange dataChange) {
            return Collections.singletonList(dataChange.getSchemaName());
        } else if (change instanceof MergeColumnChange columnChange1) {
            return Collections.singletonList(columnChange1.getSchemaName());
        } else if (change instanceof ModifyDataTypeChange typeChange) {
            return Collections.singletonList(typeChange.getSchemaName());
        } else if (change instanceof RenameColumnChange columnChange) {
            return Collections.singletonList(columnChange.getSchemaName());
        } else if (change instanceof RenameSequenceChange sequenceChange) {
            return Collections.singletonList(sequenceChange.getSchemaName());
        } else if (change instanceof RenameTableChange tableChange) {
            return Collections.singletonList(tableChange.getSchemaName());
        } else if (change instanceof RenameViewChange viewChange) {
            return Collections.singletonList(viewChange.getSchemaName());
        } else if (change instanceof SetColumnRemarksChange remarksChange1) {
            return Collections.singletonList(remarksChange1.getSchemaName());
        } else if (change instanceof SetTableRemarksChange remarksChange) {
            return Collections.singletonList(remarksChange.getSchemaName());
        }
        return Collections.emptyList();
    }

    @AutoService({ChangeRule.class})
    public static class SchemaNameRuleImpl extends AbstractLintRule implements ChangeRule<AbstractChange> {

        private static final String NAME = "schema-name";
        private static final String MESSAGE = "Schema name '%s' does not follow pattern '%s'";

        public SchemaNameRuleImpl() {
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
            return getSchemaName(change).stream().anyMatch(schemaName -> checkPattern(schemaName, change));
        }

        @Override
        public String getMessage(AbstractChange change) {
            String joined = getSchemaName(change).stream().filter(schemaName -> checkMandatoryPattern(schemaName, change)).collect(Collectors.joining(","));
            return formatMessage(joined, getConfig().getPatternString());
        }

    }

    @AutoService({ChangeRule.class})
    public static class NoSchemaNameRuleImpl extends AbstractLintRule implements ChangeRule<AbstractChange> {

        private static final String NAME = "no-schema-name";
        private static final String MESSAGE = "Schema names are not allowed in this project";

        public NoSchemaNameRuleImpl() {
            super(NAME, MESSAGE);
        }

        @Override
        public Class<AbstractChange> getChangeType() {
            return AbstractChange.class;
        }

        @Override
        public boolean invalid(AbstractChange change) {
            return getSchemaName(change).stream().anyMatch(this::checkBlank);
        }
    }

}
