package org.beanmaker.v2.runtime.util;

import org.beanmaker.v2.runtime.ErrorMessage;
import org.beanmaker.v2.runtime.PlatformMessage;
import org.beanmaker.v2.runtime.WarningMessage;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests the common type of the error and warning messages. This class is deliberately not in the package of
 * {@link PlatformMessage}: like the code of an application, it can only use what is public.
 */
class PlatformMessageTest {

    private static final ErrorMessage ERROR = new ErrorMessage(42, "name", "Name", "\"Name\" is required");
    private static final WarningMessage WARNING = new WarningMessage(42, "Check the data");

    private static List<String> getTexts(List<? extends PlatformMessage> messages) {
        return messages.stream().map(PlatformMessage::getMessage).toList();
    }

    @Test
    void errorsAndWarningsCanBeHandledByTheSameCode() {
        assertEquals(List.of("\"Name\" is required"), getTexts(List.of(ERROR)));
        assertEquals(List.of("Check the data"), getTexts(List.of(WARNING)));
        assertEquals(
                List.of("name", PlatformMessage.GLOBAL_MESSAGE_MARKER),
                Stream.of(ERROR, WARNING).map(message -> message.getFieldName()).toList());
    }

    @Test
    void mixedMessagesCanBeConvertedToJson() {
        var json = PlatformMessage.toJsonArray(List.of(ERROR, WARNING));
        assertEquals(2, json.length());
        assertEquals(42, json.getJSONObject(0).getLong("idBean"));
        assertEquals("\"Name\" is required", json.getJSONObject(0).getString("message"));
        assertEquals("Check the data", json.getJSONObject(1).getString("message"));
    }

    @Test
    void messagesAboutTheWholeBeanHaveNoField() {
        assertEquals(PlatformMessage.GLOBAL_MESSAGE_MARKER, WARNING.getFieldName());
        assertEquals(PlatformMessage.GLOBAL_MESSAGE_MARKER, WARNING.getFieldLabel());
    }

}
