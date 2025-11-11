package sock;
import java.net.*;
import java.io.*;
public class ServerThread extends Thread{
	Socket connSocket;
	
	public ServerThread(Socket connSocket) {
		this.connSocket = connSocket;
	}
	public void run() {
		try {
			BufferedReader inFromClient = new BufferedReader(new InputStreamReader(connSocket.getInputStream()));
			DataOutputStream outToClient = new DataOutputStream(connSocket.getOutputStream());

			String requestLine = inFromClient.readLine();
			System.out.println("Request: " + requestLine);

			String filename = "test1.html";
			if (requestLine != null && requestLine.startsWith("GET")) {
				String[] parts = requestLine.split(" ");
				if (parts.length > 1) {
					String requestedFile = parts[1].substring(1); // Remove leading '/'
					if (!requestedFile.isEmpty()) {
						filename = requestedFile;
					}
				}
			}
			String contentType = ContentType(filename);
			byte[] fileContent1 = read("/var/www/java/" + filename);

			outToClient.write("HTTP/1.1 200 OK\r\n".getBytes());
			outToClient.write(contentType.getBytes());
			outToClient.write(("Content-Length: " + fileContent1.length + "\r\n").getBytes());
			outToClient.write("\r\n".getBytes()); // End of headers

			// Send file content
			outToClient.write(fileContent1);

			connSocket.close();
		} catch (IOException e) {
			e.printStackTrace();
		}		



	}

	public String ContentType(String docuname) {
//returns the Content-Type headerline for a given document-name
		if (docuname.endsWith(".html")){
			return ("Content-Type: text/html\r\n");
		} else if (docuname.endsWith(".gif")) {
			return ("Content-Type: image/gif\r\n");
		} else if (docuname.endsWith(".png")) {
			return ("Content-Type: image/png\r\n");
		} else if (docuname.endsWith(".jpg")) {
			return ("Content-Type: image/jpg\r\n");
		} else if (docuname.endsWith(".js")) {
			return ("Content-Type: text/javascript\r\n");
		} else if (docuname.endsWith(".css")) {
			return ("Content-Type: text/css\r\n");
		} else {
			return ("Content-Type: text/plain\r\n");
		}
	}

	public byte[] read(String aInputFileName) throws FileNotFoundException {
// returns the content of a file in a binary array
		System.out.println("Reading in binary file named : " + aInputFileName);
		File file = new File(aInputFileName);
		System.out.println("File size: " + file.length());
		byte[] result = new byte[(int) file.length()];

		try {
			InputStream input = null;
			try {
				int totalBytesRead = 0;
				input = new BufferedInputStream(new FileInputStream(file));
				while (totalBytesRead < result.length) {
					int bytesRemaining = result.length - totalBytesRead;
					int bytesRead = input.read(result, totalBytesRead, bytesRemaining);
// input.read() returns -1, 0, or more :
					if (bytesRead > 0) {
						totalBytesRead = totalBytesRead + bytesRead;
					}
				}
				System.out.println("Num bytes read: " + totalBytesRead);
			} finally {

				if (input != null) {
					input.close();
					System.out.println("Closing input stream.");
				}
			}
		} catch (FileNotFoundException ex) {
			throw ex;
		} catch (IOException ex) {
			ex.printStackTrace();
		}
		return result;
	}

}
