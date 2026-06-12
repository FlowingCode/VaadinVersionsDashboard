<%@ page trimDirectiveWhitespaces="true" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>  
<html>  
    <head>  
        <title>Home</title>
        <style>
            body {
              display: flex;
              flex-direction: column;
              height: 100vh;
              margin: 0;
              padding: 8px;
              padding-bottom: 0;
              box-sizing: border-box;
              overflow-x: hidden;
              font-family: monospace;
            }
            
            h1 {
              margin-top: 0;
            }
            
            #listing {
              flex-grow: 1;
            }
            
            #footer {
              font-family: 'DejaVu Sans', Arial, Helvetica, sans-serif;
              font-size: 9pt;
              display: flex;
              margin-top: 8px;
              padding-bottom: 8px;
              flex-wrap: wrap;
            }
            
            #copyright {
              text-transform: uppercase;
              flex-grow: 1;
            }
            
            td {
            	vertical-align: top
            }
            
            td.content {
            	width: 100%;
    			display: flex;
				flex-wrap: wrap;
    		}
    
    		td.content span:first-child {
        		min-width: 325px;
        	}
            
        </style>  
    </head>
      
    <body>
        <h1>Vaadin versions</h1>
        
        <div>
        This is a NON OFFICIAL reference. For an official statement on which versions are supported, see <a href="https://vaadin.com/roadmap">vaadin.com</a>.
        A summary of past releases is available <a href="https://mvnrepository.com/artifact/com.vaadin/vaadin-bom">here</a>.
         </div>
         
        <div class="sep"><hr></div>
        
        <div id="listing">
        <table>
			<c:forEach var="major" items="${versions}">
			<tr>
        		<td style="border: 1px solid"> <table>
					<c:forEach var="minor" items="${major.minors}">
					<c:if test="${minor.supported}">
		        		<tr>
		        			<td style="width: 6ex"><b>${minor.minorString}</b>
		        			<td class="content">
		        			<span>
		        				<c:choose>
		        					<c:when test="${not empty minor.endOfSupport}">has support until ${minor.endOfSupport}</c:when>
		        					<c:otherwise>has ongoing support</c:otherwise>
		        				</c:choose>
		        				<c:if test="${minor.requiresSubscription}">&nbsp;(requires subscription)</c:if>.
		        			</span>
		        			<span>
		        				Last release: ${minor.lastReleaseVersion} (${minor.lastReleaseDate})
		        			</span>	
					</c:if>
					</c:forEach>
				</table>
			</c:forEach>
        </table>
        </div>
        
        <div class='sep'><hr></div>
        <div id="footer">
            <span id="copyright">
                Copyright (C) 2024-2026 <a href="https://www.flowingcode.com">Flowing Code S.A.</a>
            </span>
            <span>
            Last Updated: ${lastUpdated} 
            </span>
        </div>
    </body>  
</html>