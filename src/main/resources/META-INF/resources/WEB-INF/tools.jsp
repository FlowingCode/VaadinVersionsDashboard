<%@ page trimDirectiveWhitespaces="true" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>  
<html>  
    <head>  
        <title>Supported tools</title>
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

            table {
                border-collapse: collapse;
            }

            th, td {
                text-align: start;
                border: 1px solid; 
                padding: 0 1ex;
            }

            #listing td:empty { background: #ccc }

            .toggle-disabled, .toggle-disabled a {
                color: gray;
                text-decoration: none;
                pointer-events: none
            }

            <c:if test='${params.count("supported","default","shouldwork")==1}'>
                .toggle-hide, .toggle-hide a {
                    color: gray;
                    text-decoration: none;
                    pointer-events: none
                }
            </c:if>
        </style>
        
    </head>
      
    <body>
        <h1>Supported tools</h1>

        <div>
        This is a NON OFFICIAL reference of which versions of
        <c:choose>
            <c:when test='${params.has("node") and not params.has("npm") and not params.has("pnpm") and not params.has("bun")}'>
                <b>Node</b>,
            </c:when>
            <c:otherwise>
                <a href='tools${params.add("node").del("npm").del("pnpm").del("bun")}'>Node</a>,
            </c:otherwise>
        </c:choose>

        <c:choose>
            <c:when test='${not params.has("node") and params.has("npm") and not params.has("pnpm") and not params.has("bun")}'>
                <b>NPM</b>,
            </c:when>
            <c:otherwise>
                <a href='tools${params.del("node").add("npm").del("pnpm").del("bun")}'>NPM</a>,
            </c:otherwise>
        </c:choose>

        <c:choose>
            <c:when test='${not params.has("node") and not params.has("npm") and params.has("pnpm") and not params.has("bun")}'>
                <b>PNPM</b>
            </c:when>
            <c:otherwise>
                <a href='tools${params.del("node").del("npm").add("pnpm").del("bun")}'>PNPM</a>
            </c:otherwise>
        </c:choose> and

        <c:choose>
            <c:when test='${not params.has("node") and not params.has("npm") and not params.has("pnpm") and params.has("bun")}'>
                <b>Bun</b>
            </c:when>
            <c:otherwise>
                <a href='tools${params.del("node").del("npm").del("pnpm").add("bun")}'>Bun</a>
            </c:otherwise>
        </c:choose>

        <c:if test='${params.count("node", "npm", "pnpm", "bun") != 4}'>
            <span>[<a href='tools${params.del("node").del("npm").del("pnpm").del("bun")}'>show all</a>]</span>
        </c:if>

        are compatible with each version of Vaadin Flow.
        <p></p>
        
        <div>
        <c:choose>
            <c:when test='${params.has("bun") and params.has("supported") and not params.has("node") and not params.has("npm") and not params.has("pnpm")}'>
                <span class="toggle-disabled">[hide]</span>
            </c:when>
            <c:when test='${params.has("supported")}'>
                <span class="toggle-hide">[<a href='tools${params.del("supported")}'>hide</a>]</span>
            </c:when>
            <c:otherwise>
                <span class="toggle-show">[<a href='tools${params.add("supported")}'>show</a>]</span>
            </c:otherwise>
        </c:choose>
        Supported version: minimum supported version.
        </div>
         
        <div>
        <c:choose>
            <c:when test='${params.has("default")}'>
                <span class="toggle-hide">[<a href='tools${params.del("default")}'>hide</a>]</span>
            </c:when>
            <c:when test='${params.has("bun") and not params.has("node") and not params.has("npm") and not params.has("pnpm")}'>
                <span class="toggle-disabled">[show]</span>
            </c:when>
            <c:otherwise>
                <span class="toggle-show">[<a href='tools${params.add("default")}'>show</a>]</span>
            </c:otherwise>
        </c:choose>
        Default version that is installed if tool is not installed or the installed version is older than &lt;<i>supported</i>&gt;.
        </div>

        <div>
        <c:choose>
            <c:when test='${params.has("shouldwork")}'>
                <span class="toggle-hide">[<a href='tools${params.del("shouldwork")}'>hide</a>]</span>
            </c:when>
            <c:when test='${params.has("bun") and not params.has("node") and not params.has("npm") and not params.has("pnpm")}'>
                <span class="toggle-disabled">[show]</span>
            </c:when>
            <c:otherwise>
                <span class="toggle-show">[<a href='tools${params.add("shouldwork")}'>show</a>]</span>
            </c:otherwise>
        </c:choose>
        Should Work: not supported but should still work.
        </div>
        
        </div>

        <div class="sep"><hr></div>

        <div id="listing">
        <table>
            <tr>
            <th rowspan="2" style="vertical-align:bottom">Vaadin Flow</th>
            <c:forEach var="cell" items="${data.headers1}">
                <c:if test="${not empty cell}">
                    <th colspan="${cell.size}">${cell.text}</th>
                </c:if>
            </c:forEach>
            </tr>

            <tr>
            <c:forEach var="cell" items="${data.headers2}">
                <th>${cell.text}</th>
            </c:forEach>
            </tr>

            <c:forEach var="row" items="${data.rows}">
            <tr>
                <th>${row.version}</th>
                <c:forEach var="cell" items="${row.columns}">
                    <c:if test="${not empty cell}">
                        <c:choose>
                            <c:when test="${cell.size==1}">
                                <td>${cell.text}</td>
                            </c:when>
                            <c:otherwise>
                                <td rowspan="${cell.size}">${cell.text}</td>
                            </c:otherwise>
                        </c:choose>
                    </c:if>
                </c:forEach>
            </c:forEach>
        </table>
        </div>

        <div class='sep'><hr></div>
        <div id="footer">
            <span id="copyright">
                Copyright (C) 2024-2025 <a href="https://www.flowingcode.com">Flowing Code S.A.</a>
            </span>
            <span>
            Last Updated: ${lastUpdated} 
            </span>
        </div>
    </body>  
</html>
