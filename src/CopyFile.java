import java.io.*;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.*;

public class CopyFile extends JFrame{
	
	private JTextField tfFrom;
	private JTextField tfTo;
	private JButton btnCopy;
	private JProgressBar progress;

	public CopyFile() {
		setTitle("Copy File");
		setSize(400, 200);
		setLocationRelativeTo(null);
		setResizable(false);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		
		Box b, b1, b2, b3 ,b4;
		add(b = Box.createVerticalBox());
		
		b.add(b1 = Box.createHorizontalBox()); b.add(Box.createVerticalStrut(10));
		b.add(b2 = Box.createHorizontalBox()); b.add(Box.createVerticalStrut(10));
		b.add(b3 = Box.createHorizontalBox()); b.add(Box.createVerticalStrut(10));
		b.add(b4 = Box.createHorizontalBox()); b.add(Box.createVerticalStrut(10));
		
		JLabel lblFrom, lblTo;
		b1.add(lblFrom = new JLabel("From: ")); b1.add(tfFrom = new JTextField());
		b2.add(lblTo = new JLabel("To: ")); b2.add(tfTo = new JTextField());
		
		b3.add(btnCopy = new JButton("Copy...."));
		b4.add(progress = new JProgressBar());
		progress.setStringPainted(true);
		
		b.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		lblTo.setPreferredSize(lblFrom.getPreferredSize());
		
		tfFrom.setText("E:\\CongNghePhanMem\\Chuong02_QuyTrinh_PhatTrien_PhanMem.pdf");
		tfTo.setText("E:\\CongNghePhanMem\\Chuong01_Tongquan_CNPM.pdf");
		
		btnCopy.addActionListener((e) -> {
			File fileFrom = new File(tfFrom.getText().trim());
			File fileTo = new File(tfTo.getText().trim());
			CopyTask  task =new CopyTask(fileFrom,fileTo);
			task.execute();
			task.addPropertyChangeListener(evt->{
				if("progress".equals(evt.getPropertyName())){
					progress.setValue((Integer) evt.getNewValue());
				}

			});
		});
	}
	
	public static void main(String[] args) throws InvocationTargetException, InterruptedException {
		SwingUtilities.invokeLater(() -> new CopyFile().setVisible(true));
	}

}

class CopyTask extends SwingWorker<Long, Long> {
 private File fileFrom;
 private File fileTo;

	public CopyTask(File fileFrom, File fileTo) {
		this.fileFrom = fileFrom;
		this.fileTo = fileTo;
	}

	@Override
	protected Long doInBackground() throws Exception {
		long size = Files.size(Path.of(fileFrom.getAbsolutePath()));
		long n =0L;
		try(
				FileInputStream from = new FileInputStream(fileFrom);
				BufferedInputStream in = new BufferedInputStream(from);

				FileOutputStream to = new FileOutputStream(fileTo);
				BufferedOutputStream out = new BufferedOutputStream(to);
				){
				while(in.available()>0){
					byte[]buff = new byte[1024];
					int x = in.read(buff);


					out.write(buff,0,x);
					n+=x;
					publish(n);
					setProgress((int) (n*100/size));
				}
		}
		return size;
	}

	@Override
	protected void done() {

		try {
			long size = get();// lấy kết quả trả về của doing backGround
			JOptionPane.showMessageDialog(null,"Completed .Size"+size);
		} catch (ExecutionException e) {
			throw new RuntimeException(e);
		} catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

	@Override
	protected void process(List<Long> chunks) {
		System.out.println(chunks);
	}
}
