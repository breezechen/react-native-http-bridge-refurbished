declare module "react-native-http-bridge-refurbished" {
    function start(
        port: number,
        serviceName: string,
        callback: (request: {
            requestId: string;
            postData?: {};
            getData?: Record<string, string>;
            headers?: Record<string, string>;
            type: string;
            url: string;
        }) => void
    ): void;

    function stop(): void;

    function respond(
        requestId: string,
        code: number,
        type: string,
        body: string
    ): void;

    export type RawRequest = {
        requestId: string;
        postData?: {};
        getData?: Record<string, string>;
        headers?: Record<string, string>;
        type: string;
        url: string;
    };

    export class Request<T> {
        public readonly requestId: string;
        public readonly postData?: {};
        public readonly getData?: Record<string, string>;
        public readonly headers: Record<string, string>;
        public readonly type: string;
        public readonly url: string;

        constructor(rawRequest: RawRequest);

        public get data();
        public get urlData(): Record<string, string> | undefined;

        /**
         * Get a header value (case-insensitive)
         * @param name - Header name
         * @returns Header value or undefined if not found
         */
        public getHeader(name: string): string | undefined;
    }

    export class Response {
        private readonly requestId: string;
        public closed: boolean;

        constructor(requestId: string);

        public send(code: number, type: string, body: string);

        /**
         * Send binary data as response
         * @param code - HTTP status code
         * @param type - Content type (e.g., 'application/octet-stream')
         * @param base64Body - Base64-encoded binary data
         */
        public sendBinary(code: number, type: string, base64Body: string);

        public json(obj: object, code?: number);

        public html(html: string, code?: number);
    }

    export type HttpCallback<T> = (
        request: Request<T>,
        response: Response,
    ) => Promise<object | void>;

    export type HttpCallbackContainer<T> = {
        method: string;
        url: string;
        callback: HttpCallback<T>;
    };

    export class BridgeServer {
        public static server: BridgeServer;

        public serviceName: string;
        private callbacks: HttpCallbackContainer<any>[];

        constructor(serviceName: string, devMode?: boolean);

        public get(url: string, callback: HttpCallback<any>);

        public post<T>(url: string, callback: HttpCallback<T>);

        public put<T>(url: string, callback: HttpCallback<T>);

        public delete<T>(url: string, callback: HttpCallback<T>);

        public patch<T>(url: string, callback: HttpCallback<T>);

        public use(callback: HttpCallback<any>);

        public listen(port: number);

        public stop();
    }
}
