package com.documenteditor.patterns.decorator;

public class CSSDecorator extends ExporterDecorator {
    private String cssStyles;
    
    public CSSDecorator(Exporter exporter, String cssStyles) {
        super(exporter);
        this.cssStyles = cssStyles;
    }
    
    @Override
    public String export(String content) {
        String baseContent = super.export(content);
        return injectCSS(baseContent);
    }
    
    private String injectCSS(String html) {
        int headEnd = html.indexOf("</head>");
        if (headEnd != -1) {
            String cssInjection = "<style>\n" + cssStyles + "\n</style>\n";
            return html.substring(0, headEnd) + cssInjection + html.substring(headEnd);
        }
        return html;
    }
    
    @Override
    public String getDescription() {
        return wrappedExporter.getDescription() + " + CSS Styling";
    }
}