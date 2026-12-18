package com.example;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DriveLinkConverterTest {

    @Test
    public void convertsStandardFileShareLink() {
        String input = "https://drive.google.com/file/d/1JS0hsrSyeZZf4qBH3efK8oXU5EBthMkj/view?usp=drivesdk";
        DriveLinkConverter.Result result = DriveLinkConverter.convert(input);

        assertTrue(result.isSuccess());
        assertEquals("1JS0hsrSyeZZf4qBH3efK8oXU5EBthMkj", result.getFileId());
        assertEquals(
                "https://drive.google.com/uc?id=1JS0hsrSyeZZf4qBH3efK8oXU5EBthMkj&export=download",
                result.getDirectLink()
        );
    }

    @Test
    public void convertsOpenIdLink() {
        String input = "https://drive.google.com/open?id=1JS0hsrSyeZZf4qBH3efK8oXU5EBthMkj";
        DriveLinkConverter.Result result = DriveLinkConverter.convert(input);

        assertTrue(result.isSuccess());
        assertEquals(
                "https://drive.google.com/uc?id=1JS0hsrSyeZZf4qBH3efK8oXU5EBthMkj&export=download",
                result.getDirectLink()
        );
    }

    @Test
    public void convertsMultiAccountFileLink() {
        String input = "https://drive.google.com/file/u/0/d/1JS0hsrSyeZZf4qBH3efK8oXU5EBthMkj/view?usp=sharing";
        DriveLinkConverter.Result result = DriveLinkConverter.convert(input);

        assertTrue(result.isSuccess());
        assertEquals(
                "https://drive.google.com/uc?id=1JS0hsrSyeZZf4qBH3efK8oXU5EBthMkj&export=download",
                result.getDirectLink()
        );
    }

    @Test
    public void convertsWrappedMultiLineLink() {
        String input = "https://drive.google.com/file/d\n/1JS0hsrSyeZZf4qBH3efK8oXU5EBthMkj\n/view?usp=drivesdk";
        DriveLinkConverter.Result result = DriveLinkConverter.convert(input);

        assertTrue(result.isSuccess());
        assertEquals(
                "https://drive.google.com/uc?id=1JS0hsrSyeZZf4qBH3efK8oXU5EBthMkj&export=download",
                result.getDirectLink()
        );
    }

    @Test
    public void rejectsFolderLink() {
        String input = "https://drive.google.com/drive/folders/1JS0hsrSyeZZf4qBH3efK8oXU5EBthMkj?usp=sharing";
        DriveLinkConverter.Result result = DriveLinkConverter.convert(input);

        assertFalse(result.isSuccess());
        assertEquals(DriveLinkConverter.ErrorType.FOLDER_NOT_SUPPORTED, result.getErrorType());
    }

    @Test
    public void rejectsEmptyAndInvalidLinks() {
        DriveLinkConverter.Result empty = DriveLinkConverter.convert("   ");
        assertFalse(empty.isSuccess());
        assertEquals(DriveLinkConverter.ErrorType.EMPTY, empty.getErrorType());

        DriveLinkConverter.Result invalid = DriveLinkConverter.convert("https://example.com/file/123");
        assertFalse(invalid.isSuccess());
        assertEquals(DriveLinkConverter.ErrorType.INVALID_LINK, invalid.getErrorType());
    }
}
