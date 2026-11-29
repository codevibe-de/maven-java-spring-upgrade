package pizza.importer;

import tools.jackson.dataformat.csv.CsvMapper;
import tools.jackson.dataformat.csv.CsvSchema;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.AbstractHttpMessageConverter;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;

import java.io.IOException;
import java.util.List;

/**
 * Reads a list of {@link ProductRequestData} from a {@code text/csv} request body.
 */
public class ProductRequestDataCsvConverter
        extends AbstractHttpMessageConverter<List<ProductRequestData>> {

    public static final MediaType TEXT_CSV = MediaType.valueOf("text/csv");

    public ProductRequestDataCsvConverter() {
        super(TEXT_CSV);
    }

    @Override
    protected boolean supports(Class<?> clazz) {
        return true;
    }

    /**
     * Read only: without this, the converter would claim every response, because {@link #supports}
     * accepts every class and custom converters come before the default ones.
     */
    @Override
    public boolean canWrite(Class<?> clazz, MediaType mediaType) {
        return false;
    }

    @Override
    public List<ProductRequestData> readInternal(
            Class<? extends List<ProductRequestData>> clazz,
            HttpInputMessage inputMessage
    ) throws IOException, HttpMessageNotReadableException {
        var csvMapper = new CsvMapper();
        CsvSchema schema = csvMapper.schemaFor(ProductRequestData.class)
                .withHeader()
                .withStrictHeaders(true)
                .withColumnSeparator(',');
        return csvMapper.readerFor(ProductRequestData.class)
                .with(schema)
                .<ProductRequestData>readValues(inputMessage.getBody())
                .readAll();
    }

    @Override
    protected void writeInternal(List<ProductRequestData> products, HttpOutputMessage outputMessage) throws HttpMessageNotWritableException {
        throw new UnsupportedOperationException();
    }
}
