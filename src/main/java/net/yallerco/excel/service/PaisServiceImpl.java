package net.yallerco.excel.service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;

import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.yallerco.excel.entity.Pais;
import net.yallerco.excel.repository.PaisRepository;

@Service
@AllArgsConstructor
@Slf4j
public class PaisServiceImpl implements PaisService{
	
	private static final String SHEET_NAME = "Lista Paises";
    private static final String FONT_TYPE = "Arial";
    private static final String COLUMN_PAIS_NAME = "Nombre Pais";
    private static final String COLUMN_PAIS_CAPITAL = "Capital";
    private static final String COLUMN_PAIS_CODIGO = "Codigo";
    private static final String REPORTS_PATH_WITH_NAME = "reports/Sales-%s";
    private static final String REPORTS_PATH = "reports";
    private static final String FILE_TYPE= ".xlsx";
    private static final String FILE_NAME= "Sales-%s.xlsx";
	
	private final PaisRepository paisRepository;
	

	@Override
	public byte[] readFile() {
		try {
			this.createReport();
			var path = Paths.get(REPORTS_PATH, String.format(FILE_NAME, LocalDate.now().getMonth())).toAbsolutePath();
			return Files.readAllBytes(path);
		} catch (IOException e) {
			throw new RuntimeException();
		}
	}
	
	private void createReport() {
		var workbook = new XSSFWorkbook();
		//crea hoja
		var sheet = workbook.createSheet(SHEET_NAME);
		
		//poner el index y el ancho para las cabeceras
		sheet.setColumnWidth(0, 5000);
		sheet.setColumnWidth(1, 7000);
		sheet.setColumnWidth(2, 3000);
		
		var header = sheet.createRow(0);
		var headerStyle = workbook.createCellStyle();
		headerStyle.setFillForegroundColor(IndexedColors.VIOLET.getIndex());//color de celda
		headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		
		//establecer el tipo de fuente
		var font = workbook.createFont();
		font.setFontName(FONT_TYPE);
		//tamaño
		font.setFontHeightInPoints((short)16);//16 y lo casteamos a short
		font.setBold(true);
		//agregamos al header el font
		headerStyle.setFont(font);
		
		var headerCell = header.createCell(0);
		headerCell.setCellValue(COLUMN_PAIS_NAME);
		headerCell.setCellStyle(headerStyle);
		
		headerCell = header.createCell(1);
		headerCell.setCellValue(COLUMN_PAIS_CAPITAL);
		headerCell.setCellStyle(headerStyle);
		
		headerCell = header.createCell(2);
		headerCell.setCellValue(COLUMN_PAIS_CODIGO);
		headerCell.setCellStyle(headerStyle);
		
		var style = workbook.createCellStyle();
		style.setWrapText(true);
		
		var paises = this.paisRepository.findAll();
		var rowPosicion = 1;
		
		for(Pais pais: paises) {
			var row = sheet.createRow(rowPosicion);
			var cell = row.createCell(0);
			cell.setCellValue(pais.getPais());
			cell.setCellStyle(style);
			
			cell = row.createCell(1);
			cell.setCellValue(pais.getCapital());
			cell.setCellStyle(style);
			
			cell = row.createCell(2);
			cell.setCellValue(pais.getCodigo());
			cell.setCellStyle(style);
			
			//cambiar a la siguiente fila
			rowPosicion++;
		}
		
		//lo adecuado es enviar a un servidor archivo , solo lo guardaremos en local
		var report = new File(String.format(REPORTS_PATH_WITH_NAME, LocalDate.now().getMonth()));
		
		//crear carpeta llamada reporte, click derecho en proyecto
		
		//pat relativo
		var path = report.getAbsolutePath();
		var fileLocation = path + FILE_TYPE;
		
		try(var outputStream = new FileOutputStream(fileLocation)){
			workbook.write(outputStream);
			workbook.close();
		}catch (IOException e) {
			log.error("Cant create Excel", e);
			throw new RuntimeException();
		}
		
		
	}
	
	

}
