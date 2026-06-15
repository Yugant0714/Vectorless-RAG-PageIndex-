package com.example.Vectorless_RAG;
import com.example.Vectorless_RAG.models.PageData;
import com.example.Vectorless_RAG.models.PageIndex;
import org.springframework.ai.document.Document;
import org.springframework.core.io.FileSystemResource;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer {
    public List<PageData> loadPdf() {

        PagePdfDocumentReader reader = new PagePdfDocumentReader(
                new FileSystemResource(
                        "C:/Users/YUGANT SINGH/Downloads/Java Programming.pdf"
                )
        );
        List<Document> documents = reader.get();
        List<PageData> pages = new ArrayList<>();
        int pageNumber = 1;
        for(Document doc : documents){
            pages.add(
                    new PageData(
                            pageNumber++,
                            doc.getText()
                    )
            );
        }
//        System.out.println(pages);
        return pages;
    }
//    public List<PageIndex> getPageIndexes() {
//        List<PageIndex> pageIndexes = new ArrayList<>();
//        List<PageData> pages = loadPdf();
//        int pageNumber = 1;
//        for(PageData page : pages){
//            String title = page
//                    .getContent()
//                    .split("\\R")[0]
//                    .trim();
//            pageIndexes.add(new PageIndex(
//                  pageNumber++,
//                  title
//            ));
//        }
//        System.out.println(pageIndexes);
//        return pageIndexes;
//    }
public List<PageIndex> getPageIndexes() {
    List<PageIndex> pageIndexes = new ArrayList<>();
    List<PageData> pages = loadPdf();
    int pageNumber = 1;
    for (PageData page : pages) {
        // Remove excessive whitespace and get meaningful content
        String content = page.getContent()
                .replaceAll("[ \\t]+", " ")  // collapse spaces/tabs
                .replaceAll("\\n{2,}", "\n") // collapse multiple newlines
                .replaceAll("(?m)^\\s+", "") // remove leading spaces per line
                .trim();

        // Take first 300 chars as title/summary
        String summary = content.substring(0, Math.min(300, content.length()));
        pageIndexes.add(new PageIndex(pageNumber++, summary));
    }
    return pageIndexes;
}
}
