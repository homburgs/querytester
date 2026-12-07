/*
 * The MIT License (MIT)
 *
 * Copyright © 2022 Sven Homburg, <homburgs@gmail.com>
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the “Software”), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED “AS IS”, WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */

package com.hsofttec.querytester.completion;

import com.ceyoniq.nscale.al.core.Session;
import com.ceyoniq.nscale.al.core.cfg.IndexingPropertyDefinition;
import com.hsofttec.querytester.AppContext;
import com.hsofttec.querytester.icons.PluginIcons;
import com.hsofttec.querytester.services.ConnectionService;
import com.hsofttec.querytester.ui.notifiers.DocumentAreaChangedNotifier;
import com.hsofttec.querytester.utils.NqlLiterals;
import org.fife.ui.autocomplete.AutoCompletion;
import org.fife.ui.autocomplete.BasicCompletion;
import org.fife.ui.autocomplete.Completion;
import org.fife.ui.autocomplete.DefaultCompletionProvider;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class NqlCompletionProvider extends DefaultCompletionProvider {
    private static final ConnectionService CONNECTION_SERVICE = ConnectionService.getInstance( );

    /**
     * characters separating the prefix to complete from the text before it
     */
    private static final String PREFIX_SEPARATORS = ".!?,()";

    private final List<IndexingPropertyDefinition> indexingPropertyDefinitions = new ArrayList<>( );

    public NqlCompletionProvider() {
        setAutoActivationRules(true, "%$");
        AppContext.eventBus().subscribe(DocumentAreaChangedNotifier.class, this::dcumentAreaChanged);
        rebuildCompletions();
    }

    /**
     * install auto-completion (auto-activation while typing, Ctrl+Space) on the given text component
     */
    public AutoCompletion install(JTextComponent textComponent) {
        AutoCompletion autoCompletion = new NqlAutoCompletion(this);
        autoCompletion.setListCellRenderer(new NqlCompletionCellRenderer());
        autoCompletion.setAutoActivationEnabled(true);
        autoCompletion.setAutoActivationDelay(300);
        autoCompletion.install(textComponent);
        return autoCompletion;
    }

    @Override
    protected boolean isValidChar(char ch) {
        return !Character.isWhitespace(ch) && PREFIX_SEPARATORS.indexOf(ch) < 0;
    }

    public void dcumentAreaChanged( String selectedDocumentAreaName ) {
        Session session = CONNECTION_SERVICE.getSession( );
        indexingPropertyDefinitions.clear( );
        if ( session != null ) {
            List<IndexingPropertyDefinition> definitions = session.getConfigurationService( ).getIndexingPropertyDefinitions( selectedDocumentAreaName );
            indexingPropertyDefinitions.addAll( definitions );
        }
        rebuildCompletions();
    }

    private void rebuildCompletions() {
        List<Completion> completions = new ArrayList<>();
        for (NqlLiterals.Literal literal : NqlLiterals.LITERALS) {
            BasicCompletion completion = literal.isFunction()
                    ? new FunctionCompletion(this, literal.text(), typeTextFor(literal.category()))
                    : new BasicCompletion(this, literal.text(), typeTextFor(literal.category()));
            completion.setIcon(iconFor(literal.category()));
            completions.add(completion);
        }

        for (IndexingPropertyDefinition indexingPropertyDefinition : indexingPropertyDefinitions) {
            completions.add(new BasicCompletion(this, indexingPropertyDefinition.getName().getName()));
        }

        clear();
        addCompletions(completions);
    }

    private static String typeTextFor(NqlLiterals.Category category) {
        return switch (category) {
            case KEYWORD -> "keyword";
            case OPERATOR -> "operator";
            case CONSTANT -> "constant";
            case CONTEXT_VARIABLE -> "context var";
            case FUNCTION -> "function";
        };
    }

    private static Icon iconFor(NqlLiterals.Category category) {
        return switch (category) {
            case KEYWORD -> PluginIcons.NODE_STATIC;
            case OPERATOR -> PluginIcons.NODE_PARAMETER;
            case CONSTANT -> PluginIcons.NODE_CONSTANT;
            case CONTEXT_VARIABLE -> PluginIcons.NODE_VARIABLE;
            case FUNCTION -> PluginIcons.NODE_FUNCTION;
        };
    }

    /**
     * function literal: inserts "name()", caret is placed inside the parentheses by {@link NqlAutoCompletion}
     */
    private static class FunctionCompletion extends BasicCompletion {
        FunctionCompletion(DefaultCompletionProvider provider, String text, String shortDesc) {
            super(provider, text, shortDesc);
        }

        @Override
        public String getReplacementText() {
            return super.getReplacementText() + "()";
        }
    }

    private static class NqlAutoCompletion extends AutoCompletion {
        NqlAutoCompletion(NqlCompletionProvider provider) {
            super(provider);
        }

        @Override
        protected void insertCompletion(Completion completion, boolean typedParamListStartChar) {
            super.insertCompletion(completion, typedParamListStartChar);
            if (completion instanceof FunctionCompletion) {
                JTextComponent textComponent = getTextComponent();
                textComponent.setCaretPosition(textComponent.getCaretPosition() - 1);
            }
        }
    }

    /**
     * plain text renderer, operators like "<=" would break the HTML based default renderer
     */
    private static class NqlCompletionCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof BasicCompletion completion) {
                String shortDescription = completion.getShortDescription();
                setText(shortDescription == null ? completion.getInputText() : completion.getInputText() + "   " + shortDescription);
                setIcon(completion.getIcon());
            }
            return this;
        }
    }
}
